package com.familymeeting.web.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户挑战实体 (fm_user_challenges)
 *
 * @author familymeeting
 */
public class FmUserChallenge {

    private Long id;
    private Long userId;
    private Long templateId;
    private String title;
    private LocalDate weekStart;
    private LocalDate weekEnd;
    private Integer totalDays;
    private Integer checkedDays;
    private String status;
    private String aiReview;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getWeekStart() { return weekStart; }
    public void setWeekStart(LocalDate weekStart) { this.weekStart = weekStart; }

    public LocalDate getWeekEnd() { return weekEnd; }
    public void setWeekEnd(LocalDate weekEnd) { this.weekEnd = weekEnd; }

    public Integer getTotalDays() { return totalDays; }
    public void setTotalDays(Integer totalDays) { this.totalDays = totalDays; }

    public Integer getCheckedDays() { return checkedDays; }
    public void setCheckedDays(Integer checkedDays) { this.checkedDays = checkedDays; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAiReview() { return aiReview; }
    public void setAiReview(String aiReview) { this.aiReview = aiReview; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
