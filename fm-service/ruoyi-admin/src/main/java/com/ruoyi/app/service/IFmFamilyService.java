package com.ruoyi.app.service;

import java.util.List;
import com.ruoyi.app.domain.FmFamily;

/**
 * 家庭信息Service接口
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public interface IFmFamilyService 
{
    /**
     * 查询家庭信息
     * 
     * @param id 家庭信息主键
     * @return 家庭信息
     */
    public FmFamily selectFmFamilyById(Long id);

    /**
     * 查询家庭信息列表
     * 
     * @param fmFamily 家庭信息
     * @return 家庭信息集合
     */
    public List<FmFamily> selectFmFamilyList(FmFamily fmFamily);

    /**
     * 新增家庭信息
     * 
     * @param fmFamily 家庭信息
     * @return 结果
     */
    public int insertFmFamily(FmFamily fmFamily);

    /**
     * 修改家庭信息
     * 
     * @param fmFamily 家庭信息
     * @return 结果
     */
    public int updateFmFamily(FmFamily fmFamily);

    /**
     * 批量删除家庭信息
     * 
     * @param ids 需要删除的家庭信息主键集合
     * @return 结果
     */
    public int deleteFmFamilyByIds(Long[] ids);

    /**
     * 删除家庭信息信息
     * 
     * @param id 家庭信息主键
     * @return 结果
     */
    public int deleteFmFamilyById(Long id);

    /**
     * 根据用户ID查询家庭信息
     * 
     * @param userId 用户ID
     * @return 家庭信息
     */
    public FmFamily selectFmFamilyByUserId(Long userId);

    /**
     * 更新家庭价值观
     * 
     * @param fmFamily 家庭信息
     * @return 结果
     */
    public int updateFmFamilySign(FmFamily fmFamily);

    /**
     * 创建家庭并添加成员
     * 
     * @param fmFamily 家庭信息
     * @param members 家庭成员列表
     * @param selectedMemberIndex 选中的成员索引
     * @param userId 当前用户ID
     * @return 结果
     */
    public int createFamilyWithMembers(FmFamily fmFamily, List<com.ruoyi.app.domain.FmFamilyMember> members, int selectedMemberIndex, Long userId);
}