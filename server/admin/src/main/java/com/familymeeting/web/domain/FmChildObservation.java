package com.familymeeting.web.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 孩子观察记录实体 (fm_child_observations)
 *
 * @author familymeeting
 */
public class FmChildObservation {

    private Long id;
    private Long userId;
    private Long childProfileId;
    private String content;
    private String mood;
    private LocalDate observedAt;
    private String imageUrl;
    private String thumbUrl;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getChildProfileId() { return childProfileId; }
    public void setChildProfileId(Long childProfileId) { this.childProfileId = childProfileId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }

    public LocalDate getObservedAt() { return observedAt; }
    public void setObservedAt(LocalDate observedAt) { this.observedAt = observedAt; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getThumbUrl() { return thumbUrl; }
    public void setThumbUrl(String thumbUrl) { this.thumbUrl = thumbUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
