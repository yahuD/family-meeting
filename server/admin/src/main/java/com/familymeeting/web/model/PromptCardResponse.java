package com.familymeeting.web.model;

/**
 * 提示卡片响应
 *
 * @author familymeeting
 */
public class PromptCardResponse {

    private Long id;
    private String title;
    private String description;
    private String promptText;
    private String icon;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPromptText() { return promptText; }
    public void setPromptText(String promptText) { this.promptText = promptText; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
