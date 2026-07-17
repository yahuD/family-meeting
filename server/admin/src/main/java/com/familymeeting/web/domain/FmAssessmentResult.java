package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 用户自助测评结果实体 (fm_assessment_results)
 *
 * @author familymeeting
 */
public class FmAssessmentResult {

    private Long id;
    private Long userId;
    private String assessmentType;
    private Integer assessmentVersion;
    private String answersJson;
    private String scoresJson;
    private String primaryStyle;
    private String secondaryStyle;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getAssessmentType() { return assessmentType; }
    public void setAssessmentType(String assessmentType) { this.assessmentType = assessmentType; }

    public Integer getAssessmentVersion() { return assessmentVersion; }
    public void setAssessmentVersion(Integer assessmentVersion) { this.assessmentVersion = assessmentVersion; }

    public String getAnswersJson() { return answersJson; }
    public void setAnswersJson(String answersJson) { this.answersJson = answersJson; }

    public String getScoresJson() { return scoresJson; }
    public void setScoresJson(String scoresJson) { this.scoresJson = scoresJson; }

    public String getPrimaryStyle() { return primaryStyle; }
    public void setPrimaryStyle(String primaryStyle) { this.primaryStyle = primaryStyle; }

    public String getSecondaryStyle() { return secondaryStyle; }
    public void setSecondaryStyle(String secondaryStyle) { this.secondaryStyle = secondaryStyle; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
