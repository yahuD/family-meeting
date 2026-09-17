package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * AI 用户画像实体 (ai_user_profile)
 *
 * @author familymeeting
 */
public class AiUserProfile {

    private Long id;
    private Long userId;
    private String profileJson;
    private Integer version;
    /** 最近提取状态: success/empty/invalid_json/api_error/error */
    private String lastExtractStatus;
    private LocalDateTime lastExtractAt;
    /** 失败原因（仅失败时有值） */
    private String lastExtractError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getProfileJson() { return profileJson; }
    public void setProfileJson(String profileJson) { this.profileJson = profileJson; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getLastExtractStatus() { return lastExtractStatus; }
    public void setLastExtractStatus(String lastExtractStatus) { this.lastExtractStatus = lastExtractStatus; }

    public LocalDateTime getLastExtractAt() { return lastExtractAt; }
    public void setLastExtractAt(LocalDateTime lastExtractAt) { this.lastExtractAt = lastExtractAt; }

    public String getLastExtractError() { return lastExtractError; }
    public void setLastExtractError(String lastExtractError) { this.lastExtractError = lastExtractError; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
