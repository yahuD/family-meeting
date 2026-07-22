package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 双人匹配控制器 — 父母型格
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/match")
public class MatchController extends BaseController {

    @Autowired
    private MatchService matchService;

    /**
     * 生成邀请码
     */
    @PostMapping("/invite-code")
    public AjaxResult generateInviteCode() {
        try {
            Long userId = getUserId();
            Map<String, Object> result = matchService.generateInviteCode(userId);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 查询邀请码对应的匹配信息
     */
    @GetMapping("/invite/{code}")
    public AjaxResult getByCode(@PathVariable String code) {
        Map<String, Object> match = matchService.getMatchByCode(code);
        if (match == null) {
            return error("邀请码无效或已过期");
        }
        return success(match);
    }

    /**
     * 接受邀请完成匹配
     */
    @PostMapping("/invite/{code}/accept")
    public AjaxResult acceptInvite(@PathVariable String code) {
        try {
            Long userId = getUserId();
            Map<String, Object> result = matchService.acceptMatch(userId, code);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 获取匹配报告
     */
    @GetMapping("/report/{matchId}")
    public AjaxResult getReport(@PathVariable Long matchId) {
        Map<String, Object> report = matchService.getMatchReport(matchId);
        if (report == null) {
            return error("匹配记录不存在");
        }
        return success(report);
    }

    /**
     * 获取当前用户的匹配状态（服务端唯一真相来源）
     */
    @GetMapping("/my-status")
    public AjaxResult myStatus() {
        Long userId = getUserId();
        Map<String, Object> result = matchService.getMyStatus(userId);
        return success(result);
    }

    /**
     * 绑定已有伴侣（已测评用户跳过评估直接匹配）
     */
    @PostMapping("/bind/{code}")
    public AjaxResult bindMatch(@PathVariable String code) {
        try {
            Long userId = getUserId();
            Map<String, Object> result = matchService.acceptMatch(userId, code);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }
}
