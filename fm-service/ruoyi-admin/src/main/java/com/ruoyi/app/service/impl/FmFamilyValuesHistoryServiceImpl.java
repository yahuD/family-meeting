package com.ruoyi.app.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.FmFamilyValuesHistoryMapper;
import com.ruoyi.app.domain.FmFamilyValuesHistory;
import com.ruoyi.app.service.IFmFamilyValuesHistoryService;
import com.ruoyi.common.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 家庭价值观变更历史Service业务层处理
 * 
 * @author 董巍
 * @date 2026-01-28
 */
@Service
public class FmFamilyValuesHistoryServiceImpl implements IFmFamilyValuesHistoryService 
{
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private FmFamilyValuesHistoryMapper fmFamilyValuesHistoryMapper;

    /**
     * 查询家庭价值观变更历史
     * 
     * @param id 家庭价值观变更历史主键
     * @return 家庭价值观变更历史
     */
    @Override
    public FmFamilyValuesHistory selectFmFamilyValuesHistoryById(Long id)
    {
        return fmFamilyValuesHistoryMapper.selectFmFamilyValuesHistoryById(id);
    }

    /**
     * 查询家庭价值观变更历史列表
     * 
     * @param fmFamilyValuesHistory 家庭价值观变更历史
     * @return 家庭价值观变更历史
     */
    @Override
    public List<FmFamilyValuesHistory> selectFmFamilyValuesHistoryList(FmFamilyValuesHistory fmFamilyValuesHistory)
    {
        return fmFamilyValuesHistoryMapper.selectFmFamilyValuesHistoryList(fmFamilyValuesHistory);
    }

    /**
     * 新增家庭价值观变更历史
     * 
     * @param fmFamilyValuesHistory 家庭价值观变更历史
     * @return 结果
     */
    @Override
    public int insertFmFamilyValuesHistory(FmFamilyValuesHistory fmFamilyValuesHistory)
    {
        fmFamilyValuesHistory.setCreateTime(new Date());
        fmFamilyValuesHistory.setChangeTime(new Date());
        return fmFamilyValuesHistoryMapper.insertFmFamilyValuesHistory(fmFamilyValuesHistory);
    }

    /**
     * 修改家庭价值观变更历史
     * 
     * @param fmFamilyValuesHistory 家庭价值观变更历史
     * @return 结果
     */
    @Override
    public int updateFmFamilyValuesHistory(FmFamilyValuesHistory fmFamilyValuesHistory)
    {
        return fmFamilyValuesHistoryMapper.updateFmFamilyValuesHistory(fmFamilyValuesHistory);
    }

    /**
     * 批量删除家庭价值观变更历史
     * 
     * @param ids 需要删除的家庭价值观变更历史主键
     * @return 结果
     */
    @Override
    public int deleteFmFamilyValuesHistoryByIds(Long[] ids)
    {
        return fmFamilyValuesHistoryMapper.deleteFmFamilyValuesHistoryByIds(ids);
    }

    /**
     * 删除家庭价值观变更历史信息
     * 
     * @param id 家庭价值观变更历史主键
     * @return 结果
     */
    @Override
    public int deleteFmFamilyValuesHistoryById(Long id)
    {
        return fmFamilyValuesHistoryMapper.deleteFmFamilyValuesHistoryById(id);
    }

    /**
     * 根据家庭ID查询价值观变更历史
     * 
     * @param familyId 家庭ID
     * @return 价值观变更历史列表
     */
    @Override
    public List<FmFamilyValuesHistory> selectFmFamilyValuesHistoryByFamilyId(Long familyId)
    {
        return fmFamilyValuesHistoryMapper.selectFmFamilyValuesHistoryByFamilyId(familyId);
    }

    /**
     * 查询家庭价值观变更历史记录数
     * 
     * @param familyId 家庭ID
     * @return 记录数
     */
    @Override
    public int countFmFamilyValuesHistoryByFamilyId(Long familyId)
    {
        return fmFamilyValuesHistoryMapper.countFmFamilyValuesHistoryByFamilyId(familyId);
    }

    /**
     * 记录家庭价值观变更历史
     * 
     * @param familyId 家庭ID
     * @param oldValues 旧价值观
     * @param newValues 新价值观
     * @param changeBy 变更人ID
     * @return 结果
     */
    @Override
    public int recordValuesChange(Long familyId, String oldValues, String newValues, Long changeBy)
    {
        try {
            FmFamilyValuesHistory history = new FmFamilyValuesHistory();
            history.setFamilyId(familyId);
            history.setOldValues(oldValues);
            history.setNewValues(newValues);
            history.setChangeBy(changeBy);
            history.setChangeTime(new Date());
            history.setCreateBy(changeBy.toString());
            history.setCreateTime(new Date());
            history.setRemark("家庭价值观变更记录");
            
            return fmFamilyValuesHistoryMapper.insertFmFamilyValuesHistory(history);
        } catch (Exception e) {
            logger.error("记录家庭价值观变更历史失败", e);
            throw new ServiceException("记录家庭价值观变更历史失败: " + e.getMessage());
        }
    }
}