package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * AI 对话失败留痕实体 (fm_chat_failures)
 *
 * 记录消息持久化之前/降级路径上的失败，使"无法生成"类现象可追踪。
 *
 * @author familymeeting
 */
public class FmChatFailure {

    private Long id;
    private Long userId;
    private Integer scenarioId;
    private Integer childAge;
    /** 失败阶段: ai_api_mock/ai_api_fallback/stream_dispatch/send_unhandled */
    private String stage;
    private String error;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Integer getScenarioId() { return scenarioId; }
    public void setScenarioId(Integer scenarioId) { this.scenarioId = scenarioId; }

    public Integer getChildAge() { return childAge; }
    public void setChildAge(Integer childAge) { this.childAge = childAge; }

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
