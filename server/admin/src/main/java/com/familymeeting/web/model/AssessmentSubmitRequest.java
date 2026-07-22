package com.familymeeting.web.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 提交测评请求
 */
public class AssessmentSubmitRequest {

    private String assessmentType = "parenting_style";

    @NotNull(message = "题库版本号不能为空")
    private Integer assessmentVersion;

    @NotEmpty(message = "答案不能为空")
    @Valid
    private List<AnswerItem> answers;

    /** 可选，从匹配邀请进入时携带，测评成功后自动完成匹配 */
    private String inviteCode;

    public String getAssessmentType() { return assessmentType; }
    public void setAssessmentType(String assessmentType) { this.assessmentType = assessmentType; }

    public Integer getAssessmentVersion() { return assessmentVersion; }
    public void setAssessmentVersion(Integer assessmentVersion) { this.assessmentVersion = assessmentVersion; }

    public List<AnswerItem> getAnswers() { return answers; }
    public void setAnswers(List<AnswerItem> answers) { this.answers = answers; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public static class AnswerItem {

        @NotNull(message = "题号不能为空")
        private Integer questionId;

        @NotBlank(message = "选项不能为空")
        private String optionKey;

        @NotBlank(message = "风格不能为空")
        private String style;

        public Integer getQuestionId() { return questionId; }
        public void setQuestionId(Integer questionId) { this.questionId = questionId; }

        public String getOptionKey() { return optionKey; }
        public void setOptionKey(String optionKey) { this.optionKey = optionKey; }

        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }
    }
}
