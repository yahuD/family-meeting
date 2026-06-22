package com.familymeeting.controller;

import com.familymeeting.common.ApiResponse;
import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 微信小程序登录
     * POST /api/v1/auth/login/wechat
     * Body: { "code": "wx.login() 返回的 code" }
     */
    @Anonymous
    @PostMapping("/login/wechat")
    public ApiResponse<Map<String, String>> loginByWechat(@RequestBody Map<String, String> body) {
        // TODO: 用 code 调用微信 API 换取 openid
        // 此处先用 openid 占位，后续接入微信服务端 SDK
        String openid = body.getOrDefault("openid", "");
        String unionid = body.getOrDefault("unionid", "");

        if (openid.isEmpty()) {
            return ApiResponse.error("缺少 openid，请通过微信 code 换取");
        }

        String token = authService.loginByWechat(openid, unionid);
        return ApiResponse.ok(Map.of("token", token));
    }
}
