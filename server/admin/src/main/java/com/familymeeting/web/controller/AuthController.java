package com.familymeeting.web.controller;

import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.common.core.domain.entity.SysUser;
import com.familymeeting.common.core.domain.model.LoginUser;
import com.familymeeting.common.core.ip.IpBlacklistService;
import com.familymeeting.common.utils.ip.AttackDetector;
import com.familymeeting.common.utils.ip.IpUtils;
import com.familymeeting.framework.web.service.TokenService;
import com.familymeeting.web.config.WechatProperties;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmPartnerSourceMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.model.WechatLoginRequest;
import com.familymeeting.web.model.WechatLoginResponse;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import tools.jackson.databind.ObjectMapper;

/**
 * 认证控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/auth")
public class AuthController extends BaseController {

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private FmPartnerSourceMapper partnerSourceMapper;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private WechatProperties wechatProperties;

    @Autowired
    private IpBlacklistService ipBlacklistService;

    private static final String WECHAT_CODE2SESSION_URL =
        "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /** 微信 js_code 白名单：仅允许字母数字、短横线、下划线，长度 1-128 */
    private static final Pattern WX_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,128}$");

    /** 公众号归因来源码白名单：字母数字/短横线/下划线，长度 1-32（对齐 getwxacodeunlimit scene 限制） */
    private static final Pattern SOURCE_CHANNEL_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,32}$");

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(3))
        .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 登出 — JWT 无状态，客户端删除 token 即可，服务端仅返回成功
     */
    @PostMapping("/logout")
    public AjaxResult logout() {
        return success("已登出");
    }

    /**
     * 刷新 token — 使用旧 token 换取新 token
     */
    @PostMapping("/refresh-token")
    @Anonymous
    public AjaxResult refreshToken(jakarta.servlet.http.HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (loginUser == null) {
            return error("令牌无效或已过期");
        }
        String newToken = tokenService.createToken(loginUser);
        return success(Map.of("token", newToken));
    }

    @PostMapping("/wechat-login")
    @Anonymous
    public AjaxResult wechatLogin(@RequestBody WechatLoginRequest request) {
        if (request.getCode() == null || request.getCode().isEmpty()) {
            return error("登录凭证code不能为空");
        }

        // 白名单校验：微信 js_code 仅含字母数字/短横线/下划线，防止 JNDI/SQL/XSS 等注入攻击
        if (!WX_CODE_PATTERN.matcher(request.getCode()).matches()) {
            // 如果包含高置信度攻击特征，自动封禁 IP
            String attackType = AttackDetector.detect(request.getCode());
            if (attackType != null) {
                String clientIp = IpUtils.getIpAddr();
                if (!IpUtils.internalIp(clientIp)) {
                    ipBlacklistService.block(clientIp, attackType);
                    logger.warn("检测到攻击请求并封禁IP: ip={}, attackType={}, code={}",
                            clientIp, attackType, request.getCode());
                }
            }
            logger.warn("拒绝非法格式的js_code: {}", request.getCode());
            return error("登录凭证code格式非法");
        }

        String appSource = request.getAppSource() != null ? request.getAppSource() : "family_meeting";

        // 公众号合作归因来源：白名单 + 号主表存在性 + 目标端校验，未知/端不匹配码忽略不落库
        String sourceChannel = normalizeSourceChannel(request.getSourceChannel(), appSource);

        // 根据来源选择对应的 appid/secret
        String appid = wechatProperties.getAppid();
        String secret = wechatProperties.getSecret();
        if ("parent_type".equals(appSource)) {
            appid = wechatProperties.getParentTypeAppid();
            secret = wechatProperties.getParentTypeSecret();
        }

        // 调用微信 code2Session
        String realOpenid;
        String realUnionid;
        try {
            Map<String, Object> wxResult = code2Session(appid, secret, request.getCode());
            if (wxResult.containsKey("errcode")) {
                int errcode = ((Number) wxResult.get("errcode")).intValue();
                String errmsg = (String) wxResult.get("errmsg");
                logger.error("微信登录失败: errcode={}, errmsg={}", errcode, errmsg);
                return error("微信登录失败: " + errmsg);
            }
            realOpenid = (String) wxResult.get("openid");
            realUnionid = (String) wxResult.get("unionid");  // null if WeChat doesn't return it (开放平台未绑定)
            if (realUnionid != null && realUnionid.isEmpty()) realUnionid = null;
            logger.info("微信code2Session成功: appSource={}, openid={}, unionid={}", appSource, realOpenid, realUnionid);
        } catch (Exception e) {
            logger.error("调用微信code2Session异常", e);
            return error("登录服务异常，请稍后重试");
        }

        if (realOpenid == null || realOpenid.isEmpty()) {
            return error("获取微信用户信息失败");
        }

        // 一次查询同时匹配 openid 和 unionid（优先 openid 精确匹配）
        FmUser user = userMapper.findByOpenidOrUnionid(realOpenid, realUnionid);

        boolean isNewUser = (user == null);
        boolean needUpdateUnionid = false;

        if (isNewUser) {
            // 新用户注册（last_login_at 由数据库 DEFAULT CURRENT_TIMESTAMP 自动设置）
            user = new FmUser();
            user.setOpenid(realOpenid);
            user.setUnionid(realUnionid);
            user.setAppSource(appSource);
            user.setSourceChannel(sourceChannel);
            user.setNickname("用户" + generateRandomCode(4));
            user.setAvatarUrl("");
            try {
                userMapper.insert(user);
                logger.info("新用户注册: appSource={}, openid={}, userId={}", appSource, realOpenid, user.getId());
            } catch (DuplicateKeyException e) {
                // 并发登录竞态：另一个请求已插入同 openid 用户，回查已有记录转老用户流程
                logger.warn("并发注册冲突，回查已有用户: openid={}", realOpenid);
                user = userMapper.findByOpenidOrUnionid(realOpenid, realUnionid);
                if (user == null) {
                    throw e; // 极端情况：回查仍不存在，重抛
                }
                isNewUser = false;
            }
        }

        if (!isNewUser) {
            // 已有用户：检查 unionid 是否需要补全（含并发竞态转老用户的情况）
            if (realUnionid != null && !realUnionid.isEmpty()
                && !realUnionid.equals(user.getUnionid())) {
                needUpdateUnionid = true;
            }
        }

        // 一次写入：合并 unionid 补全 + last_login_at 更新
        if (needUpdateUnionid) {
            userMapper.updateUnionidAndLastLogin(realOpenid, realUnionid);
            user.setUnionid(realUnionid);
            logger.info("UnionID补全: openid={}, unionid={}", realOpenid, realUnionid);
        } else if (!isNewUser) {
            // 已有用户仅更新登录时间
            userMapper.updateLastLogin(user.getId());
        }

        // 老用户首次归因：source_channel 为空时补写（COALESCE 保证不覆盖非空来源）
        if (!isNewUser && sourceChannel != null && user.getSourceChannel() == null) {
            userMapper.updateSourceChannelIfNull(realOpenid, sourceChannel);
            user.setSourceChannel(sourceChannel);
            logger.info("老用户归因补写: openid={}, sourceChannel={}", realOpenid, sourceChannel);
        }

        LoginUser loginUser = buildLoginUser(user);
        String token = tokenService.createToken(loginUser);

        WechatLoginResponse response = new WechatLoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setOpenid(user.getOpenid());

        return success(response);
    }

    /**
     * 调用微信 code2Session 接口
     * GET https://api.weixin.qq.com/sns/jscode2session?appid=APPID&secret=SECRET&js_code=CODE&grant_type=authorization_code
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> code2Session(String appid, String secret, String code) throws Exception {
        // URL 编码防御深度：即使绕过上层白名单校验，特殊字符也会被编码从而无法注入
        String encodedCode = URLEncoder.encode(code, StandardCharsets.UTF_8);
        String url = String.format(WECHAT_CODE2SESSION_URL, appid, secret, encodedCode);

        HttpRequest httpRequest = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(java.time.Duration.ofSeconds(5))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), Map.class);
    }

    /**
     * 归一化公众号归因来源码：白名单校验；poster 为默认海报来源仅父母型格端保留；
     * 其余必须命中 fm_partner_sources 号主表且目标端（target_apps）覆盖登录端才记录，
     * 避免未知码/跨端码污染归因数据。
     */
    private String normalizeSourceChannel(String raw, String appSource) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String s = raw.trim();
        if (!SOURCE_CHANNEL_PATTERN.matcher(s).matches()) {
            logger.warn("来源码格式非法，忽略: {}", s);
            return null;
        }
        String app = "parent_type".equals(appSource) ? "parent_type" : "family_meeting";
        if ("poster".equals(s)) {
            return "parent_type".equals(app) ? s : null;
        }
        if (partnerSourceMapper.existsByCodeForApp(s, app) != null) {
            return s;
        }
        logger.warn("来源码不在号主表中或目标端不含 {}，忽略: {}", app, s);
        return null;
    }

    private LoginUser buildLoginUser(FmUser fmUser) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(fmUser.getId());
        sysUser.setUserName(fmUser.getOpenid());
        sysUser.setNickName(fmUser.getNickname());
        sysUser.setAvatar(fmUser.getAvatarUrl());

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(fmUser.getId());
        loginUser.setDeptId(0L);
        loginUser.setUser(sysUser);
        loginUser.setPermissions(Collections.singleton("app:user"));
        return loginUser;
    }

    private static final String RANDOM_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private String generateRandomCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM_CHARS.charAt(RANDOM.nextInt(RANDOM_CHARS.length())));
        }
        return sb.toString();
    }
}
