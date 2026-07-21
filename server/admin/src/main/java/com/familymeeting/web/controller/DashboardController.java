package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 仪表盘控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/dashboard")
public class DashboardController extends BaseController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取仪表盘统计数据（家晤）
     */
    @GetMapping("/stats")
    public AjaxResult getStats() {
        Map<String, Object> data = dashboardService.getStats();
        return success(data);
    }

    /**
     * 获取父母型格仪表盘统计数据
     */
    @GetMapping("/parent-type-stats")
    public AjaxResult getParentTypeStats() {
        Map<String, Object> data = dashboardService.getParentTypeStats();
        return success(data);
    }
}
