package com.familymeeting.web.controller;

import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.common.core.domain.entity.SysUser;
import com.familymeeting.common.core.domain.model.LoginUser;
import com.familymeeting.framework.web.service.TokenService;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.model.WechatLoginRequest;
import com.familymeeting.web.model.WechatLoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

/**
 * 认证控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController extends BaseController {

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private TokenService tokenService;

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

    @PostMapping("/wechat-login")
    @Anonymous
    public AjaxResult wechatLogin(@RequestBody WechatLoginRequest request) {
        if (request.getCode() == null || request.getCode().isEmpty()) {
            return error("登录凭证code不能为空");
        }

        // 模拟微信登录：根据code生成mock openid
        // 真实环境中需要调用微信 code2Session 接口
        String mockOpenid = generateMockOpenid(request.getCode());
        String mockUnionid = "unionid_" + UUID.randomUUID().toString().substring(0, 8);

        // 查找或创建用户
        FmUser user = userMapper.findByOpenid(mockOpenid);
        if (user == null) {
            user = new FmUser();
            user.setOpenid(mockOpenid);
            user.setUnionid(mockUnionid);
            user.setNickname("家长用户");
            user.setAvatarUrl("");
            userMapper.insert(user);
            logger.info("新用户注册: openid={}, userId={}", mockOpenid, user.getId());
        } else if (user.getUnionid() == null) {
            // 更新unionid
            userMapper.updateUnionid(mockOpenid, mockUnionid);
            user.setUnionid(mockUnionid);
        }

        // 构建LoginUser用于JWT认证
        LoginUser loginUser = buildLoginUser(user);

        // 创建JWT令牌并存储到Redis
        String token = tokenService.createToken(loginUser);

        // 构建响应
        WechatLoginResponse response = new WechatLoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setOpenid(user.getOpenid());

        return success(response);
    }

    /**
     * 为小程序用户构建LoginUser
     */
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

    /**
     * 模拟生成openid
     * 真实环境调用: GET https://api.weixin.qq.com/sns/jscode2session?appid=APPID&secret=SECRET&js_code=CODE&grant_type=authorization_code
     */
    private String generateMockOpenid(String code) {
        // 如果code看起来像是mock id，直接使用
        if (code.startsWith("mock_")) {
            return "openid_" + code;
        }
        // 使用code的hash作为seed生成稳定的mock openid
        return "openid_" + Math.abs(code.hashCode() % 100000);
    }
}
