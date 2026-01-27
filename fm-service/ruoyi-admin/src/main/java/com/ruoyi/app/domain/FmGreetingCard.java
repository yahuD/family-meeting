package com.ruoyi.app.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 问候卡片对象 fm_greeting_card
 * 
 * @author 董巍
 * @date 2026-01-27
 */
public class FmGreetingCard extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 用户ID，关联fm_user表 */
    @Excel(name = "用户ID")
    private Long userId;

    /** 家庭名称 */
    @Excel(name = "家庭名称")
    private String familyName;

    /** 下次会议时间 */
    @Excel(name = "下次会议时间")
    private String nextMeeting;

    /** 会议次数 */
    @Excel(name = "会议次数")
    private String meetingCount;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setFamilyName(String familyName)
    {
        this.familyName = familyName;
    }

    public String getFamilyName()
    {
        return familyName;
    }

    public void setNextMeeting(String nextMeeting)
    {
        this.nextMeeting = nextMeeting;
    }

    public String getNextMeeting()
    {
        return nextMeeting;
    }

    public void setMeetingCount(String meetingCount)
    {
        this.meetingCount = meetingCount;
    }

    public String getMeetingCount()
    {
        return meetingCount;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userId", getUserId())
            .append("familyName", getFamilyName())
            .append("nextMeeting", getNextMeeting())
            .append("meetingCount", getMeetingCount())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}