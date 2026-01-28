package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.FmFamilyValuesHistory;

/**
 * 家庭价值观变更历史Mapper接口
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public interface FmFamilyValuesHistoryMapper 
{
    /**
     * 查询家庭价值观变更历史
     * 
     * @param id 家庭价值观变更历史主键
     * @return 家庭价值观变更历史
     */
    public FmFamilyValuesHistory selectFmFamilyValuesHistoryById(Long id);

    /**
     * 查询家庭价值观变更历史列表
     * 
     * @param fmFamilyValuesHistory 家庭价值观变更历史
     * @return 家庭价值观变更历史集合
     */
    public List<FmFamilyValuesHistory> selectFmFamilyValuesHistoryList(FmFamilyValuesHistory fmFamilyValuesHistory);

    /**
     * 新增家庭价值观变更历史
     * 
     * @param fmFamilyValuesHistory 家庭价值观变更历史
     * @return 结果
     */
    public int insertFmFamilyValuesHistory(FmFamilyValuesHistory fmFamilyValuesHistory);

    /**
     * 修改家庭价值观变更历史
     * 
     * @param fmFamilyValuesHistory 家庭价值观变更历史
     * @return 结果
     */
    public int updateFmFamilyValuesHistory(FmFamilyValuesHistory fmFamilyValuesHistory);

    /**
     * 删除家庭价值观变更历史
     * 
     * @param id 家庭价值观变更历史主键
     * @return 结果
     */
    public int deleteFmFamilyValuesHistoryById(Long id);

    /**
     * 批量删除家庭价值观变更历史
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFmFamilyValuesHistoryByIds(Long[] ids);

    /**
     * 根据家庭ID查询价值观变更历史
     * 
     * @param familyId 家庭ID
     * @return 价值观变更历史列表
     */
    public List<FmFamilyValuesHistory> selectFmFamilyValuesHistoryByFamilyId(Long familyId);

    /**
     * 查询家庭价值观变更历史记录数
     * 
     * @param familyId 家庭ID
     * @return 记录数
     */
    public int countFmFamilyValuesHistoryByFamilyId(Long familyId);
}