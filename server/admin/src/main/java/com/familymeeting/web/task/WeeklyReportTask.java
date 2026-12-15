package com.familymeeting.web.task;

import com.familymeeting.service.WeeklyReportService;
import com.familymeeting.web.mapper.FmMessageMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * 成长周报定时任务 (PRD P1-1)
 *
 * <p>2026-12-15 起产品口径为「用户手动生成」，本类仅作为<b>可选</b>任务保留，默认不在任何迁移脚本中
 * 种子化到 sys_job，因此新环境不会自动执行。</p>
 *
 * <p><b>生产注意</b>：若生产库 sys_job 中已配置本调用目标，则仍会按 Cron 自动为活跃用户生成周报
 * （可能覆盖用户已查看的周报并产生 AI 成本）。上线前须人工确认 sys_job 现状，确认是否需要停用。</p>
 *
 * 如需启用，在管理后台 → 系统管理 → 定时任务 中新增：
 *   任务名称：成长周报自动生成（可选任务）
 *   任务组：DEFAULT
 *   调用目标字符串：weeklyReportTask.generateWeeklyReports()
 *   Cron 表达式：0 0 8 ? * SUN
 *
 * @author familymeeting
 */
@Component("weeklyReportTask")
public class WeeklyReportTask {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportTask.class);

    @Autowired
    private WeeklyReportService weeklyReportService;

    @Autowired
    private FmMessageMapper messageMapper;

    /**
     * 为所有本周有活动的用户生成周报
     */
    public void generateWeeklyReports() {
        log.info("开始执行成长周报定时任务");
        LocalDate weekStart = WeeklyReportService.getCurrentWeekStart();
        LocalDate weekEnd = weekStart.plusDays(6);

        // 获取本周有对话活动的用户ID列表
        List<Long> activeUserIds = messageMapper.findActiveUserIdsBetween(weekStart, weekEnd);
        if (activeUserIds == null || activeUserIds.isEmpty()) {
            log.info("本周无活跃用户，跳过周报生成");
            return;
        }

        int successCount = 0;
        int skipCount = 0;
        int failCount = 0;

        for (Long userId : activeUserIds) {
            try {
                var report = weeklyReportService.generate(userId, weekStart, false);
                if (report != null) {
                    successCount++;
                } else {
                    skipCount++;
                }
            } catch (Exception e) {
                log.error("为用户 {} 生成周报失败", userId, e);
                failCount++;
            }
        }

        log.info("周报定时任务完成: 成功={}, 跳过(数据不足)={}, 失败={}", successCount, skipCount, failCount);
    }
}
