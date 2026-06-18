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

    /** 最大上下文消息数 */
    private int maxContextMessages = 20;

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public int getMaxContextMessages() { return maxContextMessages; }
    public void setMaxContextMessages(int maxContextMessages) { this.maxContextMessages = maxContextMessages; }
}
