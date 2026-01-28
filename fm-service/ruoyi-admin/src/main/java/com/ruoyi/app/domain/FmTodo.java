package com.ruoyi.app.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 待办事项对象 fm_todo
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public class FmTodo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 家庭ID，关联fm_family表 */
    @Excel(name = "家庭ID")
    private Long familyId;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 负责人 */
    @Excel(name = "负责人")
    private String assignee;

    /** 截止时间 */
    @Excel(name = "截止时间")
    private String deadline;

    /** 状态：pending-待处理，completed-已完成 */
    @Excel(name = "状态")
    private String status;

    /** 优先级：high-高，medium-中，low-低 */
    @Excel(name = "优先级")
    private String priority;

    /** 关联会议ID，关联fm_meeting表 */
    @Excel(name = "关联会议ID")
    private Long meetingId;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setFamilyId(Long familyId)
    {
        this.familyId = familyId;
    }

    public Long getFamilyId()
    {
        return familyId;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getTitle()
    {
        return title;
    }

    public void setAssignee(String assignee)
    {
        this.assignee = assignee;
    }

    public String getAssignee()
    {
        return assignee;
    }

    public void setDeadline(String deadline)
    {
        this.deadline = deadline;
    }

    public String getDeadline()
    {
        return deadline;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setPriority(String priority)
    {
        this.priority = priority;
    }

    public String getPriority()
    {
        return priority;
    }

    public void setMeetingId(Long meetingId)
    {
        this.meetingId = meetingId;
    }

    public Long getMeetingId()
    {
        return meetingId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("familyId", getFamilyId())
            .append("title", getTitle())
            .append("assignee", getAssignee())
            .append("deadline", getDeadline())
            .append("status", getStatus())
            .append("priority", getPriority())
            .append("meetingId", getMeetingId())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}