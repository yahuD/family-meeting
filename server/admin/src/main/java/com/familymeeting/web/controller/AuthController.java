package com.familymeeting.web.controller;

import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.common.core.domain.entity.SysUser;
import com.familymeeting.common.core.domain.model.LoginUser;
import com.familymeeting.framework.web.service.TokenService;
import com.familymeeting.web.config.WechatProperties;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.model.WechatLoginRequest;
import com.familymeeting.web.model.WechatLoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;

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
    private TokenService tokenService;

    @Autowired
    private WechatProperties wechatProperties;

    private static final String WECHAT_CODE2SESSION_URL =
        "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(3))
        .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 开发模式登录 — 不依赖微信 code 直接返回真实用户 token
     */
    @PostMapping("/dev-login")
    @Anonymous
    public AjaxResult devLogin(@RequestBody(required = false) Map<String, String> body) {
        String nickname = body != null ? body.getOrDefault("nickname", "开发用户") : "开发用户";
        String devOpenid = "dev_openid_fixed";

        // 查找或创建开发用户
        FmUser user = userMapper.findByOpenid(devOpenid);
        if (user == null) {
            user = new FmUser();
            user.setOpenid(devOpenid);
            user.setUnionid("dev_unionid");
            user.setNickname(nickname);
            user.setAvatarUrl("");
            userMapper.insert(user);
            logger.info("开发用户注册: openid={}, userId={}", devOpenid, user.getId());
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

        String appSource = request.getAppSource() != null ? request.getAppSource() : "family_meeting";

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
            user.setNickname("用户" + generateRandomCode(4));
            user.setAvatarUrl("");
            userMapper.insert(user);
            logger.info("新用户注册: appSource={}, openid={}, userId={}", appSource, realOpenid, user.getId());
        } else {
            // 已有用户：检查 unionid 是否需要补全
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
        String url = String.format(WECHAT_CODE2SESSION_URL, appid, secret, code);

        HttpRequest httpRequest = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(java.time.Duration.ofSeconds(5))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), Map.class);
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
