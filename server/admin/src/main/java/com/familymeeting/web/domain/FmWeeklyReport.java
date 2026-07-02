package com.familymeeting.web.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 成长周报实体 (fm_weekly_reports)
 *
 * @author familymeeting
 */
public class FmWeeklyReport {

    private Long id;
    private Long userId;
    private LocalDate weekStart;
    private LocalDate weekEnd;
    private String keywords;
    private String concernsSummary;
    private String observationsSummary;
    private String aiInsight;
    private String weeklyTip;
    private String fullContent;
    private Integer activityCount;
    private Integer isManual;
    private String status;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public LocalDate getWeekStart() { return weekStart; }
    public void setWeekStart(LocalDate weekStart) { this.weekStart = weekStart; }

    public LocalDate getWeekEnd() { return weekEnd; }
    public void setWeekEnd(LocalDate weekEnd) { this.weekEnd = weekEnd; }

    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }

    public String getConcernsSummary() { return concernsSummary; }
    public void setConcernsSummary(String concernsSummary) { this.concernsSummary = concernsSummary; }

    public String getObservationsSummary() { return observationsSummary; }
    public void setObservationsSummary(String observationsSummary) { this.observationsSummary = observationsSummary; }

    public String getAiInsight() { return aiInsight; }
    public void setAiInsight(String aiInsight) { this.aiInsight = aiInsight; }

    public String getWeeklyTip() { return weeklyTip; }
    public void setWeeklyTip(String weeklyTip) { this.weeklyTip = weeklyTip; }

    public String getFullContent() { return fullContent; }
    public void setFullContent(String fullContent) { this.fullContent = fullContent; }

    public Integer getActivityCount() { return activityCount; }
    public void setActivityCount(Integer activityCount) { this.activityCount = activityCount; }

    public Integer getIsManual() { return isManual; }
    public void setIsManual(Integer isManual) { this.isManual = isManual; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
