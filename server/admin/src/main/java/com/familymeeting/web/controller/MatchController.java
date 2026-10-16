package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
     * 获取匹配报告
     */
    @GetMapping("/report/{matchId}")
    public AjaxResult getReport(@PathVariable Long matchId) {
        Map<String, Object> report = matchService.getMatchReport(matchId, getUserId());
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

    /**
     * 双人剧场：同一场景预测伴侣选择
     */
    @PostMapping("/duet-scenario")
    public AjaxResult duetScenario(@RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            String scenarioId = (String) body.getOrDefault("scenarioId", "current");
            int userChoice = body.get("userChoice") != null
                    ? ((Number) body.get("userChoice")).intValue() : -1;
            String choiceText = (String) body.getOrDefault("choiceText", "");
            String sceneTitle = (String) body.getOrDefault("sceneTitle", "");
            String sceneDescription = (String) body.getOrDefault("sceneDescription", "");
            @SuppressWarnings("unchecked")
            List<String> sceneOptions = (List<String>) body.getOrDefault("sceneOptions", List.of());
            Map<String, Object> result = matchService.getDuetScenario(userId, scenarioId, userChoice, choiceText,
                    sceneTitle, sceneDescription, sceneOptions);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 单人侧写伴侣：凭印象 5 题预测
     */
    @PostMapping("/predict-partner")
    public AjaxResult predictPartner(@RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> answers = (List<Map<String, Object>>) body.get("answers");
            Map<String, Object> result = matchService.predictPartner(userId, answers);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 确认侧写预测，激活正式匹配
     */
    @PostMapping("/confirm-prediction")
    public AjaxResult confirmPrediction(@RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            String code = (String) body.get("code");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> corrections = (List<Map<String, Object>>) body.get("corrections");
            Map<String, Object> result = matchService.confirmPrediction(userId, code, corrections);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    // ── 管理端 ──

    /**
     * 管理端：匹配对列表（支持风格/状态筛选）
     */
    @GetMapping("/admin/list")
    public AjaxResult adminList(@RequestParam(required = false) String style,
                                @RequestParam(required = false) String status) {
        return success(matchService.getMatchListForAdmin(style, status));
    }

    /**
     * 管理端：匹配统计（总数 + 状态 + 风格组合分布）
     */
    @GetMapping("/admin/stats")
    public AjaxResult adminStats() {
        return success(matchService.getMatchStatsForAdmin());
    }
}
