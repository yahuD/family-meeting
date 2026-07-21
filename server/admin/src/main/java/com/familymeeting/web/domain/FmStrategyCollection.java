package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 策略收藏实体 (fm_strategy_collections)
 *
 * @author familymeeting
 */
public class FmStrategyCollection {

    private Long id;
    private Long userId;
    private Long scenarioRecordId;
    private String strategyTitle;
    private String strategyContent;
    private String category;
    private Integer tried;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getScenarioRecordId() { return scenarioRecordId; }
    public void setScenarioRecordId(Long scenarioRecordId) { this.scenarioRecordId = scenarioRecordId; }

    public String getStrategyTitle() { return strategyTitle; }
    public void setStrategyTitle(String strategyTitle) { this.strategyTitle = strategyTitle; }

    public String getStrategyContent() { return strategyContent; }
    public void setStrategyContent(String strategyContent) { this.strategyContent = strategyContent; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getTried() { return tried; }
    public void setTried(Integer tried) { this.tried = tried; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
