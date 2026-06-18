package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户资料控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController extends BaseController {

    @Autowired
    private ProfileService profileService;

    /**
     * 获取用户完整资料（含孩子列表）
     */
    @GetMapping
    public AjaxResult getProfile() {
        Long userId = getUserId();
        Map<String, Object> data = profileService.getUserProfile(userId);
        return success(data);
    }

    /**
     * 更新用户资料
     */
    @PutMapping
    public AjaxResult updateProfile(@RequestBody Map<String, String> body) {
        Long userId = getUserId();
        String nickname = body.get("nickname");
        String avatarUrl = body.get("avatarUrl");

        if (nickname == null && avatarUrl == null) {
            return error("至少需要提供昵称或头像");
        }

        var user = profileService.updateProfile(userId, nickname, avatarUrl);
        if (user == null) {
            return error("用户不存在");
        }
        return success(user);
    }
}
