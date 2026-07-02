package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 消息↔观察引用关系实体 (fm_message_observation_refs)
 *
 * @author familymeeting
 */
public class FmMessageObservationRef {

    private Long id;
    private Long messageId;
    private Long observationId;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMessageId() { return messageId; }
    public void setMessageId(Long messageId) { this.messageId = messageId; }

    public Long getObservationId() { return observationId; }
    public void setObservationId(Long observationId) { this.observationId = observationId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
