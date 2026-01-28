package com.ruoyi.app.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 家庭价值观变更历史表 fm_family_values_history
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public class FmFamilyValuesHistory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 家庭ID，关联fm_family表 */
    @Excel(name = "家庭ID")
    private Long familyId;

    /** 旧家庭价值观 */
    @Excel(name = "旧家庭价值观")
    private String oldValues;

    /** 新家庭价值观 */
    @Excel(name = "新家庭价值观")
    private String newValues;

    /** 修改者用户ID */
    @Excel(name = "修改者用户ID")
    private Long changeBy;

    /** 修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "修改时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date changeTime;

    /** 创建者 */
    @Excel(name = "创建者")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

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

    public void setOldValues(String oldValues)
    {
        this.oldValues = oldValues;
    }

    public String getOldValues()
    {
        return oldValues;
    }

    public void setNewValues(String newValues)
    {
        this.newValues = newValues;
    }

    public String getNewValues()
    {
        return newValues;
    }

    public void setChangeBy(Long changeBy)
    {
        this.changeBy = changeBy;
    }

    public Long getChangeBy()
    {
        return changeBy;
    }

    public void setChangeTime(Date changeTime)
    {
        this.changeTime = changeTime;
    }

    public Date getChangeTime()
    {
        return changeTime;
    }

    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    public String getCreateBy()
    {
        return createBy;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("familyId", getFamilyId())
            .append("oldValues", getOldValues())
            .append("newValues", getNewValues())
            .append("changeBy", getChangeBy())
            .append("changeTime", getChangeTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("remark", getRemark())
            .toString();
    }
}