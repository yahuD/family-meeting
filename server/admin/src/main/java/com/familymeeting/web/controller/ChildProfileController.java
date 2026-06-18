package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.ProfileService;
import com.familymeeting.web.domain.FmChildProfile;
import com.familymeeting.web.model.ChildProfileRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 孩子资料控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/api/v1/child-profiles")
public class ChildProfileController extends BaseController {

    @Autowired
    private ProfileService profileService;

    /**
     * 添加孩子资料
     */
    @PostMapping
    public AjaxResult add(@RequestBody ChildProfileRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return error("孩子姓名不能为空");
        }
        Long userId = getUserId();
        FmChildProfile profile = profileService.addChildProfile(userId, request);
        return success(profile);
    }

    /**
     * 更新孩子资料
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody ChildProfileRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return error("孩子姓名不能为空");
        }
        Long userId = getUserId();
        FmChildProfile profile = profileService.updateChildProfile(id, userId, request);
        if (profile == null) {
            return error("孩子资料不存在");
        }
        return success(profile);
    }

    /**
     * 删除孩子资料
     */
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        Long userId = getUserId();
        boolean result = profileService.deleteChildProfile(id, userId);
        return result ? success("删除成功") : error("删除失败，孩子资料不存在");
    }
}
