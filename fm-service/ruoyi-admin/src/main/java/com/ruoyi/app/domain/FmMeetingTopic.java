package com.ruoyi.app.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 会议议题对象 fm_meeting_topic
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public class FmMeetingTopic extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 议题标题 */
    @Excel(name = "议题标题")
    private String title;

    /** 议题图标 */
    @Excel(name = "议题图标")
    private String icon;

    /** 议题分类 */
    @Excel(name = "议题分类")
    private String category;

    /** 议题描述 */
    @Excel(name = "议题描述")
    private String description;

    /** 是否热门 */
    @Excel(name = "是否热门")
    private Integer isHot;

    /** 点赞数 */
    @Excel(name = "点赞数")
    private Integer likeCount;

    /** 使用次数 */
    @Excel(name = "使用次数")
    private Integer usageCount;

    /** 标签 */
    @Excel(name = "标签")
    private String tags;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getTitle()
    {
        return title;
    }

    public void setIcon(String icon)
    {
        this.icon = icon;
    }

    public String getIcon()
    {
        return icon;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public String getCategory()
    {
        return category;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getDescription()
    {
        return description;
    }

    public void setIsHot(Integer isHot)
    {
        this.isHot = isHot;
    }

    public Integer getIsHot()
    {
        return isHot;
    }

    public void setLikeCount(Integer likeCount)
    {
        this.likeCount = likeCount;
    }

    public Integer getLikeCount()
    {
        return likeCount;
    }

    public void setUsageCount(Integer usageCount)
    {
        this.usageCount = usageCount;
    }

    public Integer getUsageCount()
    {
        return usageCount;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public String getTags()
    {
        return tags;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("title", getTitle())
            .append("icon", getIcon())
            .append("category", getCategory())
            .append("description", getDescription())
            .append("isHot", getIsHot())
            .append("likeCount", getLikeCount())
            .append("usageCount", getUsageCount())
            .append("tags", getTags())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}