package com.ruoyi.app.service;

import java.util.List;
import com.ruoyi.app.domain.FmFamilyMember;

/**
 * 家庭成员信息Service接口
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public interface IFmFamilyMemberService 
{
    /**
     * 查询家庭成员信息
     * 
     * @param id 家庭成员信息主键
     * @return 家庭成员信息
     */
    public FmFamilyMember selectFmFamilyMemberById(Long id);

    /**
     * 查询家庭成员信息列表
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 家庭成员信息集合
     */
    public List<FmFamilyMember> selectFmFamilyMemberList(FmFamilyMember fmFamilyMember);

    /**
     * 新增家庭成员信息
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 结果
     */
    public int insertFmFamilyMember(FmFamilyMember fmFamilyMember);

    /**
     * 修改家庭成员信息
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 结果
     */
    public int updateFmFamilyMember(FmFamilyMember fmFamilyMember);

    /**
     * 批量删除家庭成员信息
     * 
     * @param ids 需要删除的家庭成员信息主键集合
     * @return 结果
     */
    public int deleteFmFamilyMemberByIds(Long[] ids);

    /**
     * 删除家庭成员信息信息
     * 
     * @param id 家庭成员信息主键
     * @return 结果
     */
    public int deleteFmFamilyMemberById(Long id);

    /**
     * 根据家庭ID查询家庭成员列表
     * 
     * @param familyId 家庭ID
     * @return 家庭成员列表
     */
    public List<FmFamilyMember> selectFmFamilyMemberByFamilyId(Long familyId);

    /**
     * 根据用户ID查询家庭成员信息
     * 
     * @param userId 用户ID
     * @return 家庭成员信息
     */
    public FmFamilyMember selectFmFamilyMemberByUserId(Long userId);

    /**
     * 更新家庭成员为当前用户
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 结果
     */
    public int updateFmFamilyMemberAsCurrentUser(FmFamilyMember fmFamilyMember);

    /**
     * 批量插入家庭成员信息
     * 
     * @param members 家庭成员列表
     * @return 结果
     */
    public int batchInsertFmFamilyMember(List<FmFamilyMember> members);
}