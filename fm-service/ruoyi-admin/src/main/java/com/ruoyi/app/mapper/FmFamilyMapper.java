package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.FmFamily;

/**
 * 家庭信息Mapper接口
 * 
 * @author 董巍
 * @date 2026-01-28
 */
public interface FmFamilyMapper 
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
     * 删除家庭信息
     * 
     * @param id 家庭信息主键
     * @return 结果
     */
    public int deleteFmFamilyById(Long id);

    /**
     * 批量删除家庭信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFmFamilyByIds(Long[] ids);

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
}