package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.ChallengeService;
import com.familymeeting.web.domain.FmChallengeTemplate;
import com.familymeeting.web.domain.FmUserChallenge;
import com.familymeeting.web.model.*;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 挑战控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/api/v1/challenges")
public class ChallengeController extends BaseController {

    @Autowired
    private ChallengeService challengeService;

    /**
     * 获取挑战模板列表
     */
    @GetMapping("/templates")
    public AjaxResult getTemplates() {
        List<FmChallengeTemplate> templates = challengeService.getTemplates();
        return success(templates);
    }

    /**
     * 获取当前进行中的挑战及打卡记录
     */
    @GetMapping("/current")
    public AjaxResult getCurrent() {
        Long userId = getUserId();
        ChallengeProgressResponse data = challengeService.getCurrentChallenge(userId);
        if (data.getChallenge() == null) {
            return success(data);
        }
        return success(data);
    }

    /**
     * 报名挑战
     */
    @PostMapping("/enroll")
    public AjaxResult enroll(@RequestBody ChallengeEnrollRequest request) {
        if (request.getTemplateId() == null) {
            return error("请选择挑战模板");
        }
        try {
            Long userId = getUserId();
            FmUserChallenge challenge = challengeService.enroll(userId, request);
            return AjaxResult.success("报名成功", challenge);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 每日打卡
     */
    @PostMapping("/checkin")
    public AjaxResult checkin(@RequestBody ChallengeCheckinRequest request) {
        if (request.getUserChallengeId() == null) {
            return error("挑战ID不能为空");
        }
        try {
            Long userId = getUserId();
            var checkin = challengeService.checkin(userId, request);
            return AjaxResult.success("打卡成功", checkin);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 获取历史挑战
     */
    @GetMapping("/history")
    public AjaxResult getHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = getUserId();
        PageInfo<FmUserChallenge> pageInfo = challengeService.getHistory(userId, page, pageSize);
        return success(pageInfo);
    }

    /**
     * 生成AI周回顾
     */
    @PostMapping("/{id}/review")
    public AjaxResult generateReview(@PathVariable Long id) {
        try {
            Long userId = getUserId();
            ChallengeReviewResponse review = challengeService.generateReview(userId, id);
            return success(review);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }
}
