package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.InsightService;
import com.familymeeting.web.domain.FmSavedInsight;
import com.familymeeting.web.model.InsightSaveRequest;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏洞察控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/insights")
public class InsightController extends BaseController {

    @Autowired
    private InsightService insightService;

    /**
     * 保存洞察
     */
    @PostMapping
    public AjaxResult save(@RequestBody InsightSaveRequest request) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return error("洞察内容不能为空");
        }
        Long userId = getUserId();
        FmSavedInsight insight = insightService.saveInsight(userId, request.getMessageId(), request.getContent());
        return success(insight);
    }

    /**
     * 获取洞察列表
     */
    @GetMapping
    public AjaxResult list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = getUserId();
        PageInfo<FmSavedInsight> pageInfo = insightService.listInsights(userId, page, pageSize);
        return success(pageInfo);
    }

    /**
     * 删除洞察
     */
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        Long userId = getUserId();
        boolean result = insightService.deleteInsight(id, userId);
        return result ? success("删除成功") : error("删除失败，洞察不存在");
    }

    // ── 管理端 ──

    /**
     * 管理端：收藏洞察列表（分页，可按用户筛选）
     */
    @GetMapping("/admin/list")
    public AjaxResult adminList(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return success(insightService.listInsightsForAdmin(userId, page, pageSize));
    }
}
