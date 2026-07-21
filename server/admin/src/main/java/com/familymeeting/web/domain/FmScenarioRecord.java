package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 场景训练记录实体 (fm_scenario_records)
 *
 * @author familymeeting
 */
public class FmScenarioRecord {

    private Long id;
    private Long userId;
    private String scenarioId;
    private String scenarioTitle;
    private String scenarioCategory;
    private Integer selectedOption;
    private String feedbackSummary;
    private String feedbackDetail;
    private String ageBucket;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getScenarioId() { return scenarioId; }
    public void setScenarioId(String scenarioId) { this.scenarioId = scenarioId; }

    public String getScenarioTitle() { return scenarioTitle; }
    public void setScenarioTitle(String scenarioTitle) { this.scenarioTitle = scenarioTitle; }

    public String getScenarioCategory() { return scenarioCategory; }
    public void setScenarioCategory(String scenarioCategory) { this.scenarioCategory = scenarioCategory; }

    public Integer getSelectedOption() { return selectedOption; }
    public void setSelectedOption(Integer selectedOption) { this.selectedOption = selectedOption; }

    public String getFeedbackSummary() { return feedbackSummary; }
    public void setFeedbackSummary(String feedbackSummary) { this.feedbackSummary = feedbackSummary; }

    public String getFeedbackDetail() { return feedbackDetail; }
    public void setFeedbackDetail(String feedbackDetail) { this.feedbackDetail = feedbackDetail; }

    public String getAgeBucket() { return ageBucket; }
    public void setAgeBucket(String ageBucket) { this.ageBucket = ageBucket; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
