package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.WeeklyReportService;
import com.familymeeting.web.domain.FmWeeklyReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 成长周报控制器 (PRD P1-1)
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/weekly-report")
public class WeeklyReportController extends BaseController {

    @Autowired
    private WeeklyReportService weeklyReportService;

    /**
     * 获取当前周报
     */
    @GetMapping("/current")
    public AjaxResult getCurrent(@RequestParam(required = false) String weekStart) {
        Long userId = getUserId();
        LocalDate start;
        if (weekStart != null && !weekStart.isEmpty()) {
            start = LocalDate.parse(weekStart);
        } else {
            start = WeeklyReportService.getCurrentWeekStart();
        }
        LocalDate end = start.plusDays(6);

        FmWeeklyReport report = weeklyReportService.getCurrentReport(userId, start);
        int activityCount = weeklyReportService.getWeekActivityCount(userId, start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("report", report);
        result.put("hasEnoughData", activityCount >= 2);
        result.put("activityCount", activityCount);
        return success(result);
    }

    /**
     * 手动生成周报（异步：立即返回 PENDING 状态，后台生成）
     */
    @PostMapping("/generate")
    public AjaxResult generate(@RequestBody(required = false) Map<String, String> body) {
        Long userId = getUserId();
        LocalDate weekStart;
        if (body != null && body.get("weekStart") != null && !body.get("weekStart").isEmpty()) {
            weekStart = LocalDate.parse(body.get("weekStart"));
        } else {
            weekStart = WeeklyReportService.getCurrentWeekStart();
        }

        FmWeeklyReport report = weeklyReportService.generate(userId, weekStart, true);
        if (report == null) {
            return error("本周活动记录不足（需至少2条），无法生成周报");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("report", report);
        result.put("generating", true);
        return success(result);
    }

    /**
     * 获取历史周报列表
     */
    @GetMapping("/history")
    public AjaxResult getHistory(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = getUserId();
        List<FmWeeklyReport> list = weeklyReportService.getHistory(userId, page, pageSize);
        int total = weeklyReportService.getHistoryCount(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return success(result);
    }

    /**
     * 获取指定周报详情
     */
    @GetMapping("/{id}")
    public AjaxResult getById(@PathVariable Long id) {
        // 简单实现：从 service 获取
        // 通过 history 间接查询（需要 userId 隔离）
        Long userId = getUserId();
        List<FmWeeklyReport> all = weeklyReportService.getHistory(userId, 1, 1000);
        FmWeeklyReport found = all.stream().filter(r -> r.getId().equals(id)).findFirst().orElse(null);
        if (found == null) {
            return error("周报不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("report", found);
        return success(result);
    }
}
