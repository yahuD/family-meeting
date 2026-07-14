package com.familymeeting.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 配置 (family-meeting.ai)
 *
 * @author familymeeting
 */
@Component
@ConfigurationProperties(prefix = "family-meeting.ai")
public class AiConfig {

    /** AI 模型名称 */
    private String model = "deepseek-v4-flash";

    /** API 密钥 */
    private String apiKey = "sk-36fbad02928449b39ceb0e781f9ac612";

    /** API 请求地址 */
    private String apiUrl = "https://api.deepseek.com/v1/chat/completions";

    /** 最大上下文消息数 */
    private int maxContextMessages = 20;

    /** 系统提示词文件路径（相对于工作目录或绝对路径） */
    private String systemPromptPath = "config/system-prompt.md";

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }

    public int getMaxContextMessages() { return maxContextMessages; }
    public void setMaxContextMessages(int maxContextMessages) { this.maxContextMessages = maxContextMessages; }

    public String getSystemPromptPath() { return systemPromptPath; }
    public void setSystemPromptPath(String systemPromptPath) { this.systemPromptPath = systemPromptPath; }
}
