package com.familymeeting.web.model;

/**
 * 挑战报名请求
 *
 * @author familymeeting
 */
public class ChallengeEnrollRequest {

    private Long templateId;
    private String customTitle;

    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }

    public String getCustomTitle() { return customTitle; }
    public void setCustomTitle(String customTitle) { this.customTitle = customTitle; }
}
