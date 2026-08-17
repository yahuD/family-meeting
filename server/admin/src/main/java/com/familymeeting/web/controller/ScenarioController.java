package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.ScenarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 场景训练控制器 — 父母型格
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/scenarios")
public class ScenarioController extends BaseController {

    @Autowired
    private ScenarioService scenarioService;

    /**
     * 获取今日场景
     */
    @GetMapping("/today")
    public AjaxResult today(
            @RequestParam(required = false) Integer childAge,
            @RequestParam(required = false) String exclude) {
        try {
            Long userId = getUserId();
            List<String> excludeList = exclude != null && !exclude.isEmpty()
                    ? Arrays.asList(exclude.split(",")) : Collections.emptyList();
            Map<String, Object> scene = scenarioService.getTodaysScene(userId, childAge, excludeList);
            return success(scene);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 提交场景选择
     */
    @PostMapping("/{scenarioId}/choice")
    public AjaxResult submitChoice(
            @PathVariable String scenarioId,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            Integer choiceIndex = (Integer) body.get("choiceIndex");
            Integer childAge = body.get("childAge") != null
                    ? ((Number) body.get("childAge")).intValue() : null;

            if (choiceIndex == null) {
                return error("choiceIndex 不能为空");
            }

            Map<String, Object> result = scenarioService.submitChoice(
                    userId, scenarioId, choiceIndex, childAge);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 获取场景反馈（轮询用）
     */
    @GetMapping("/{scenarioId}/feedback")
    public AjaxResult getFeedback(@RequestParam Long recordId) {
        Map<String, Object> feedback = scenarioService.getFeedback(recordId);
        if (feedback == null) {
            return error("反馈记录不存在");
        }
        return success(feedback);
    }

    /**
     * 收藏策略
     */
    @PostMapping("/collect")
    public AjaxResult collect(@RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            Long scenarioRecordId = body.get("scenarioRecordId") != null
                    ? ((Number) body.get("scenarioRecordId")).longValue() : null;
            String strategyTitle = (String) body.get("strategyTitle");
            String strategyContent = (String) body.get("strategyContent");
            String category = (String) body.get("category");

            if (strategyTitle == null || strategyContent == null || category == null) {
                return error("strategyTitle、strategyContent 和 category 不能为空");
            }

            Map<String, Object> result = scenarioService.collectStrategy(
                    userId, scenarioRecordId, strategyTitle, strategyContent, category);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 获取收藏列表
     */
    @GetMapping("/collections")
    public AjaxResult collections(@RequestParam(required = false) String category) {
        Long userId = getUserId();
        return success(scenarioService.getCollections(userId, category));
    }

    /**
     * 标记策略为已尝试
     */
    @PostMapping("/collections/{id}/tried")
    public AjaxResult markTried(@PathVariable Long id) {
        try {
            Long userId = getUserId();
            scenarioService.markTried(userId, id);
            return success();
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 风格日记周报
     */
    @GetMapping("/weekly-summary")
    public AjaxResult weeklySummary() {
        Long userId = getUserId();
        return success(scenarioService.getWeeklySummary(userId));
    }

    /**
     * 获取历史场景记录列表（供风格穿越选择）
     */
    @GetMapping("/history")
    public AjaxResult history(@RequestParam(required = false, defaultValue = "20") int limit) {
        Long userId = getUserId();
        return success(scenarioService.getRecentByUser(userId, limit));
    }

    /**
     * 风格穿越：换种风格看平行宇宙
     */
    @PostMapping("/{scenarioId}/what-if")
    public AjaxResult whatIf(
            @PathVariable String scenarioId,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            int alternativeOption = body.get("alternativeOption") != null
                    ? ((Number) body.get("alternativeOption")).intValue() : 0;
            Map<String, Object> result = scenarioService.getWhatIf(userId, scenarioId, alternativeOption);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 换个视角：同一场景同一选择，用不同理论视角重新解读。
     */
    @PostMapping("/{scenarioId}/perspective")
    public AjaxResult perspective(
            @PathVariable String scenarioId,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            String perspective = (String) body.get("perspective");
            if (perspective == null || perspective.isEmpty()) {
                return error("perspective 不能为空");
            }
            Map<String, Object> result = scenarioService.getPerspective(userId, scenarioId, perspective);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    // ── 管理端 ──

    /**
     * 管理端：场景训练记录列表
     */
    @GetMapping("/admin/records")
    public AjaxResult adminRecords(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long userId) {
        return success(scenarioService.getScenarioRecordsForAdmin(category, userId));
    }

    /**
     * 管理端：策略收藏列表
     */
    @GetMapping("/admin/collections")
    public AjaxResult adminCollections() {
        return success(scenarioService.getCollectionsForAdmin());
    }

    /**
     * 管理端：风格日记列表
     */
    @GetMapping("/admin/diaries")
    public AjaxResult adminDiaries() {
        // 全量查询所有用户的风格日记（结合 Mapper + DB）
        return success(scenarioService.getAdminStats()); // 暂用 stats 兜底，前端页面用 records+collections
    }

    /**
     * 管理端：父母型格全局统计
     */
    @GetMapping("/admin/overview")
    public AjaxResult adminOverview() {
        return success(scenarioService.getAdminStats());
    }

    /**
     * 管理端：指定用户的场景训练统计
     */
    @GetMapping("/admin/stats/{userId}")
    public AjaxResult adminStats(@PathVariable Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalRecords", scenarioService.countByUser(userId));
        data.put("totalCollections", scenarioService.countCollectionsByUser(userId));
        data.put("recentRecords", scenarioService.getRecentByUser(userId, 5));
        return success(data);
    }
}
