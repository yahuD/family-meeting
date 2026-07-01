package com.familymeeting.web.model;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * 创建/更新观察记录请求
 */
public class ObservationRequest {

    private Long childProfileId;

    @NotBlank(message = "观察内容不能为空")
    private String content;

    private String mood;

    private LocalDate observedAt;

    private String imageUrl;

    private String thumbUrl;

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
}
