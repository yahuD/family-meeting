package com.ruoyi.app.service;

import java.util.List;
import com.ruoyi.app.domain.FmFamilyValuesHistory;

/**
 * 家庭价值观变更历史Service接口
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public interface IFmFamilyValuesHistoryService 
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
     * 批量删除家庭价值观变更历史
     * 
     * @param ids 需要删除的家庭价值观变更历史主键集合
     * @return 结果
     */
    public int deleteFmFamilyValuesHistoryByIds(Long[] ids);

    /**
     * 删除家庭价值观变更历史信息
     * 
     * @param id 家庭价值观变更历史主键
     * @return 结果
     */
    public int deleteFmFamilyValuesHistoryById(Long id);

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

    /**
     * 记录家庭价值观变更历史
     * 
     * @param familyId 家庭ID
     * @param oldValues 旧价值观
     * @param newValues 新价值观
     * @param changeBy 变更人ID
     * @return 结果
     */
    public int recordValuesChange(Long familyId, String oldValues, String newValues, Long changeBy);
}