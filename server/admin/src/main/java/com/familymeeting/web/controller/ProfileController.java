package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.ProfileService;
import com.familymeeting.service.SeedService;
import com.familymeeting.service.UserProfileService;
import com.familymeeting.web.domain.AiUserProfile;
import com.familymeeting.web.domain.FmChildProfile;
import com.familymeeting.web.domain.FmUser;
import com.github.pagehelper.PageInfo;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户资料控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/profile")
public class ProfileController extends BaseController {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private SeedService seedService;

    @Autowired
    private UserProfileService userProfileService;

    private final ObjectMapper objectMapper = new ObjectMapper();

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
    // ── 管理端接口 ──

    /**
     * 获取所有小程序用户列表（管理端）
     */
    @GetMapping("/admin/users")
    public AjaxResult adminListUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) String appSource,
            @RequestParam(required = false) Integer wxReviewFlag,
            @RequestParam(required = false) String unionid) {
        PageInfo<FmUser> pageInfo = profileService.listAllUsers(page, pageSize, sortField, sortOrder, appSource, wxReviewFlag, unionid);
        return success(pageInfo);
    }

    /**
     * 获取用户的孩子列表（管理端）
     */
    @GetMapping("/admin/users/{userId}/children")
    public AjaxResult adminUserChildren(@PathVariable Long userId) {
        List<FmChildProfile> children = profileService.getUserChildren(userId);
        return success(children);
    }

    /**
     * 一键清空指定用户的所有业务数据（管理端）
     */
    @DeleteMapping("/admin/users/{userId}/data")
    public AjaxResult clearUserBusinessData(@PathVariable Long userId) {
        Map<String, Integer> counts = profileService.clearUserBusinessData(userId);
        return success(counts);
    }

    /**
     * 标记/取消标记疑似微信审核用户（管理端）
     */
    @PutMapping("/admin/users/{userId}/wx-review")
    public AjaxResult markWxReview(@PathVariable Long userId, @RequestBody Map<String, Boolean> body) {
        Boolean flag = body.get("flag");
        if (flag == null) {
            return error("缺少 flag 参数");
        }
        try {
            profileService.markWxReview(userId, flag);
            return success(flag ? "已标记" : "已取消标记");
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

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

    /**
     * 获取用户成长雷达数据（7 维度聚合）
     */
    @GetMapping("/radar")
    public AjaxResult getRadarData() {
        Long userId = getUserId();
        Map<String, Object> data = profileService.getRadarData(userId);
        return success(data);
    }

    /**
     * 管理端：指定用户成长雷达数据（7 维度调试端点）
     */
    @GetMapping("/admin/radar/{userId}")
    public AjaxResult adminRadar(@PathVariable Long userId) {
        return success(profileService.getRadarData(userId));
    }

    /**
     * 获取当前用户的 AI 画像（小程序端）
     */
    @GetMapping("/ai-profile")
    public AjaxResult getAiProfile() {
        Long userId = getUserId();
        AiUserProfile profile = userProfileService.getProfile(userId);
        if (profile == null || profile.getProfileJson() == null) {
            return success(null);
        }
        try {
            Object data = objectMapper.readValue(profile.getProfileJson(), Object.class);
            Map<String, Object> result = new HashMap<>();
            result.put("profile", data);
            result.put("version", profile.getVersion());
            result.put("updatedAt", profile.getUpdatedAt());
            return success(result);
        } catch (Exception e) {
            return error("解析画像数据失败");
        }
    }

    // ── 种子用户接口 ──

    /**
     * 提交种子用户申请（小程序端）
     */
    @PostMapping("/seed/apply")
    public AjaxResult applySeed(@RequestBody Map<String, String> body) {
        Long userId = getUserId();
        String note = body.getOrDefault("note", "");
        try {
            seedService.apply(userId, note);
            return success("申请已提交");
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 查询种子用户申请状态（小程序端）
     */
    @GetMapping("/seed/status")
    public AjaxResult getSeedStatus() {
        Long userId = getUserId();
        return success(seedService.getStatus(userId));
    }

    /**
     * 获取种子用户申请列表（管理端）
     */
    @GetMapping("/admin/seed/applicants")
    public AjaxResult adminSeedApplicants(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String seedStatus) {
        startPage();
        List<FmUser> list = seedService.listApplicants(seedStatus);
        PageInfo<FmUser> pageInfo = new PageInfo<>(list);
        // 附带统计
        Map<String, Object> result = new HashMap<>();
        result.put("list", pageInfo.getList());
        result.put("total", pageInfo.getTotal());
        result.put("counts", seedService.countByStatus());
        return success(result);
    }

    /**
     * 审核种子用户（管理端）
     */
    @PutMapping("/admin/seed/{userId}/review")
    public AjaxResult reviewSeed(@PathVariable Long userId, @RequestBody Map<String, Boolean> body) {
        Boolean approved = body.get("approved");
        if (approved == null) {
            return error("缺少 approved 参数");
        }
        try {
            seedService.review(userId, approved);
            return success(approved ? "已通过" : "已拒绝");
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }
}
