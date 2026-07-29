package com.familymeeting.web.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 风格日记周报 — 对应 fm_style_diary 表
 */
public class FmStyleDiary {

    private Long id;
    private Long userId;
    private LocalDate weekStart;
    private String diaryText;
    private Integer totalScenes;
    private Integer totalCollections;
    private Integer triedStrategies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public LocalDate getWeekStart() { return weekStart; }
    public void setWeekStart(LocalDate weekStart) { this.weekStart = weekStart; }

    public String getDiaryText() { return diaryText; }
    public void setDiaryText(String diaryText) { this.diaryText = diaryText; }

    public Integer getTotalScenes() { return totalScenes; }
    public void setTotalScenes(Integer totalScenes) { this.totalScenes = totalScenes; }

    public Integer getTotalCollections() { return totalCollections; }
    public void setTotalCollections(Integer totalCollections) { this.totalCollections = totalCollections; }

    public Integer getTriedStrategies() { return triedStrategies; }
    public void setTriedStrategies(Integer triedStrategies) { this.triedStrategies = triedStrategies; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
