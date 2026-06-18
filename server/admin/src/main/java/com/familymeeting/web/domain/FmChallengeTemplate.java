package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 挑战模板实体 (fm_challenge_templates)
 *
 * @author familymeeting
 */
public class FmChallengeTemplate {

    private Long id;
    private String title;
    private String description;
    private String category;
    private String difficulty;
    private Integer ageRangeMin;
    private Integer ageRangeMax;
    private Integer sortOrder;
    private String status;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Integer getAgeRangeMin() { return ageRangeMin; }
    public void setAgeRangeMin(Integer ageRangeMin) { this.ageRangeMin = ageRangeMin; }

    public Integer getAgeRangeMax() { return ageRangeMax; }
    public void setAgeRangeMax(Integer ageRangeMax) { this.ageRangeMax = ageRangeMax; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
