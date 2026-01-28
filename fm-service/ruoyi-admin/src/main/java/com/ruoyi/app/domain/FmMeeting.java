package com.ruoyi.app.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 会议对象 fm_meeting
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public class FmMeeting extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 家庭ID，关联fm_family表 */
    @Excel(name = "家庭ID")
    private Long familyId;

    /** 会议标题 */
    @Excel(name = "会议标题")
    private String title;

    /** 会议日期 */
    @Excel(name = "会议日期")
    private String date;

    /** 会议时间 */
    @Excel(name = "会议时间")
    private String time;

    /** 会议地点 */
    @Excel(name = "会议地点")
    private String location;

    /** 会议时长 */
    @Excel(name = "会议时长")
    private String duration;

    /** 会议状态：upcoming-即将到来，completed-已完成 */
    @Excel(name = "会议状态")
    private String status;

    /** 会议纪要 */
    @Excel(name = "会议纪要")
    private String summary;

    /** 参会成员（JSON格式） */
    @Excel(name = "参会成员")
    private String members;

    /** 会议议题（JSON格式） */
    @Excel(name = "会议议题")
    private String topics;

    /** 会议决议（JSON格式） */
    @Excel(name = "会议决议")
    private String decisions;

    /** 会议灵感（JSON格式） */
    @Excel(name = "会议灵感")
    private String inspirations;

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

    public void setDate(String date)
    {
        this.date = date;
    }

    public String getDate()
    {
        return date;
    }

    public void setTime(String time)
    {
        this.time = time;
    }

    public String getTime()
    {
        return time;
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getLocation()
    {
        return location;
    }

    public void setDuration(String duration)
    {
        this.duration = duration;
    }

    public String getDuration()
    {
        return duration;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public String getSummary()
    {
        return summary;
    }

    public void setMembers(String members)
    {
        this.members = members;
    }

    public String getMembers()
    {
        return members;
    }

    public void setTopics(String topics)
    {
        this.topics = topics;
    }

    public String getTopics()
    {
        return topics;
    }

    public void setDecisions(String decisions)
    {
        this.decisions = decisions;
    }

    public String getDecisions()
    {
        return decisions;
    }

    public void setInspirations(String inspirations)
    {
        this.inspirations = inspirations;
    }

    public String getInspirations()
    {
        return inspirations;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("familyId", getFamilyId())
            .append("title", getTitle())
            .append("date", getDate())
            .append("time", getTime())
            .append("location", getLocation())
            .append("duration", getDuration())
            .append("status", getStatus())
            .append("summary", getSummary())
            .append("members", getMembers())
            .append("topics", getTopics())
            .append("decisions", getDecisions())
            .append("inspirations", getInspirations())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}