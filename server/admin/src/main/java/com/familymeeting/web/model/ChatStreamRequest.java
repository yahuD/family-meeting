package com.familymeeting.web.model;

/**
 * AI 对话流式请求
 *
 * @author familymeeting
 */
public class ChatStreamRequest {

    private Long conversationId;
    private String message;
    private Integer childAge;
    private ChildContext childContext;
    private Integer scenarioId;

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Integer getChildAge() {
        if (childAge != null) return childAge;
        if (childContext != null && childContext.getAge() != null) return childContext.getAge();
        return null;
    }
    public void setChildAge(Integer childAge) { this.childAge = childAge; }

    public ChildContext getChildContext() { return childContext; }
    public void setChildContext(ChildContext childContext) { this.childContext = childContext; }

    public Integer getScenarioId() { return scenarioId; }
    public void setScenarioId(Integer scenarioId) { this.scenarioId = scenarioId; }

    public static class ChildContext {
        private String name;
        private Integer age;
        private String gender;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }

        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
    }
}
