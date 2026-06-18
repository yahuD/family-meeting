package com.familymeeting.web.model;

/**
 * 收藏洞察请求
 *
 * @author familymeeting
 */
public class InsightSaveRequest {

    private Long messageId;
    private String content;

    public Long getMessageId() { return messageId; }
    public void setMessageId(Long messageId) { this.messageId = messageId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
