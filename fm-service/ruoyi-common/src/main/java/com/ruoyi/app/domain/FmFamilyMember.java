package com.ruoyi.app.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 家庭成员信息对象 fm_family_member
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public class FmFamilyMember extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 成员ID */
    private Long id;

    /** 家庭ID，关联fm_family表 */
    @Excel(name = "家庭ID")
    private Long familyId;

    /** 成员姓名 */
    @Excel(name = "成员姓名")
    private String name;

    /** 成员角色（father-爸爸 mother-妈妈 son-儿子 daughter-女儿 grandpa-爷爷 grandma-奶奶 other-其他） */
    @Excel(name = "成员角色")
    private String role;

    /** 头像颜色 */
    @Excel(name = "头像颜色")
    private String avatarColor;

    /** 头像文字 */
    @Excel(name = "头像文字")
    private String avatarText;

    /** 出生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "出生日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date birthday;

    /** 是否当前登录用户（0否 1是） */
    @Excel(name = "是否当前登录用户", readConverterExp = "0=否,1=是")
    private String isCurrentUser;

    /** 关联用户ID，关联fm_user表 */
    @Excel(name = "关联用户ID")
    private Long userId;

    /** 排序序号 */
    @Excel(name = "排序序号")
    private Integer sort;

    /** 创建者 */
    @Excel(name = "创建者")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
    @Excel(name = "更新者")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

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

    public void setName(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return name;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    public String getRole()
    {
        return role;
    }

    public void setAvatarColor(String avatarColor)
    {
        this.avatarColor = avatarColor;
    }

    public String getAvatarColor()
    {
        return avatarColor;
    }

    public void setAvatarText(String avatarText)
    {
        this.avatarText = avatarText;
    }

    public String getAvatarText()
    {
        return avatarText;
    }

    public void setBirthday(Date birthday)
    {
        this.birthday = birthday;
    }

    public Date getBirthday()
    {
        return birthday;
    }

    public void setIsCurrentUser(String isCurrentUser)
    {
        this.isCurrentUser = isCurrentUser;
    }

    public String getIsCurrentUser()
    {
        return isCurrentUser;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setSort(Integer sort)
    {
        this.sort = sort;
    }

    public Integer getSort()
    {
        return sort;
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

    public void setUpdateBy(String updateBy)
    {
        this.updateBy = updateBy;
    }

    public String getUpdateBy()
    {
        return updateBy;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag()
    {
        return delFlag;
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
            .append("name", getName())
            .append("role", getRole())
            .append("avatarColor", getAvatarColor())
            .append("avatarText", getAvatarText())
            .append("birthday", getBirthday())
            .append("isCurrentUser", getIsCurrentUser())
            .append("userId", getUserId())
            .append("sort", getSort())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("remark", getRemark())
            .toString();
    }
}