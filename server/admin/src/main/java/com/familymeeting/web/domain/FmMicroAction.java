package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 今晚行动实体 (fm_micro_actions)
 *
 * 每次场景训练生成反馈后 1:1 落一行（scenario_record_id UNIQUE 幂等）。
 * action_text 为 microAction 快照，反馈记录后续变更不影响历史行动卡。
 * status 仅 pending/done/not_done；missed（过期未打卡）由查询时派生，不落库。
 *
 * @author familymeeting
 */
public class FmMicroAction {

    private Long id;
    private Long userId;
    private Long scenarioRecordId;
    private String scenarioId;
    private String scenarioCategory;
    private String actionText;
    private String actionSource;
    private String status;
    private String reaction;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime checkedAt;

    /** 关联场景标题（JOIN 查询附带，非本表列） */
    private String scenarioTitle;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getScenarioRecordId() { return scenarioRecordId; }
    public void setScenarioRecordId(Long scenarioRecordId) { this.scenarioRecordId = scenarioRecordId; }

    public String getScenarioId() { return scenarioId; }
    public void setScenarioId(String scenarioId) { this.scenarioId = scenarioId; }

    public String getScenarioCategory() { return scenarioCategory; }
    public void setScenarioCategory(String scenarioCategory) { this.scenarioCategory = scenarioCategory; }

    public String getActionText() { return actionText; }
    public void setActionText(String actionText) { this.actionText = actionText; }

    public String getActionSource() { return actionSource; }
    public void setActionSource(String actionSource) { this.actionSource = actionSource; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReaction() { return reaction; }
    public void setReaction(String reaction) { this.reaction = reaction; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    public String getScenarioTitle() { return scenarioTitle; }
    public void setScenarioTitle(String scenarioTitle) { this.scenarioTitle = scenarioTitle; }
}
