package com.ruoyi.app.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.FmFamilyMapper;
import com.ruoyi.app.mapper.FmFamilyMemberMapper;
import com.ruoyi.app.domain.FmFamily;
import com.ruoyi.app.domain.FmFamilyMember;
import com.ruoyi.app.service.IFmFamilyService;
import com.ruoyi.app.service.IFmFamilyMemberService;
import com.ruoyi.common.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

/**
 * 家庭信息Service业务层处理
 * 
 * @author 董巍
 * @date 2026-01-28
 */
@Service
public class FmFamilyServiceImpl implements IFmFamilyService 
{
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private FmFamilyMapper fmFamilyMapper;
    
    @Autowired
    private FmFamilyMemberMapper fmFamilyMemberMapper;
    
    @Autowired
    private IFmFamilyMemberService fmFamilyMemberService;

    /**
     * 查询家庭信息
     * 
     * @param id 家庭信息主键
     * @return 家庭信息
     */
    @Override
    public FmFamily selectFmFamilyById(Long id)
    {
        return fmFamilyMapper.selectFmFamilyById(id);
    }

    /**
     * 查询家庭信息列表
     * 
     * @param fmFamily 家庭信息
     * @return 家庭信息
     */
    @Override
    public List<FmFamily> selectFmFamilyList(FmFamily fmFamily)
    {
        return fmFamilyMapper.selectFmFamilyList(fmFamily);
    }

    /**
     * 新增家庭信息
     * 
     * @param fmFamily 家庭信息
     * @return 结果
     */
    @Override
    public int insertFmFamily(FmFamily fmFamily)
    {
        fmFamily.setCreateTime(new Date());
        fmFamily.setUpdateTime(new Date());
        fmFamily.setDelFlag("0");
        return fmFamilyMapper.insertFmFamily(fmFamily);
    }

    /**
     * 修改家庭信息
     * 
     * @param fmFamily 家庭信息
     * @return 结果
     */
    @Override
    public int updateFmFamily(FmFamily fmFamily)
    {
        fmFamily.setUpdateTime(new Date());
        return fmFamilyMapper.updateFmFamily(fmFamily);
    }

    /**
     * 批量删除家庭信息
     * 
     * @param ids 需要删除的家庭信息主键
     * @return 结果
     */
    @Override
    public int deleteFmFamilyByIds(Long[] ids)
    {
        return fmFamilyMapper.deleteFmFamilyByIds(ids);
    }

    /**
     * 删除家庭信息信息
     * 
     * @param id 家庭信息主键
     * @return 结果
     */
    @Override
    public int deleteFmFamilyById(Long id)
    {
        return fmFamilyMapper.deleteFmFamilyById(id);
    }

    /**
     * 根据用户ID查询家庭信息
     * 
     * @param userId 用户ID
     * @return 家庭信息
     */
    @Override
    public FmFamily selectFmFamilyByUserId(Long userId)
    {
        return fmFamilyMapper.selectFmFamilyByUserId(userId);
    }

    /**
     * 更新家庭价值观
     * 
     * @param fmFamily 家庭信息
     * @return 结果
     */
    @Override
    public int updateFmFamilySign(FmFamily fmFamily)
    {
        fmFamily.setUpdateTime(new Date());
        return fmFamilyMapper.updateFmFamilySign(fmFamily);
    }

    /**
     * 创建家庭并添加成员
     * 
     * @param fmFamily 家庭信息
     * @param members 家庭成员列表
     * @param selectedMemberIndex 选中的成员索引
     * @param userId 当前用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int createFamilyWithMembers(FmFamily fmFamily, List<FmFamilyMember> members, int selectedMemberIndex, Long userId)
    {
        try {
            // 设置家庭信息
            fmFamily.setCreateBy(userId.toString());
            fmFamily.setUpdateBy(userId.toString());
            fmFamily.setCreateTime(new Date());
            fmFamily.setUpdateTime(new Date());
            fmFamily.setDelFlag("0");
            fmFamily.setMemberCount(members.size());
            
            // 插入家庭信息
            int familyResult = fmFamilyMapper.insertFmFamily(fmFamily);
            if (familyResult <= 0) {
                throw new ServiceException("创建家庭失败");
            }
            
            // 批量插入家庭成员
            for (int i = 0; i < members.size(); i++) {
                FmFamilyMember member = members.get(i);
                member.setFamilyId(fmFamily.getId());
                member.setCreateBy(userId.toString());
                member.setUpdateBy(userId.toString());
                member.setCreateTime(new Date());
                member.setUpdateTime(new Date());
                member.setDelFlag("0");
                member.setSort(i);
                
                // 标记当前用户
                if (i == selectedMemberIndex) {
                    member.setIsCurrentUser("1");
                    member.setUserId(userId);
                } else {
                    member.setIsCurrentUser("0");
                    member.setUserId(null);
                }
            }
            
            int memberResult = fmFamilyMemberService.batchInsertFmFamilyMember(members);
            if (memberResult <= 0) {
                throw new ServiceException("添加家庭成员失败");
            }
            
            return familyResult;
        } catch (Exception e) {
            logger.error("创建家庭并添加成员失败", e);
            throw new ServiceException("创建家庭并添加成员失败: " + e.getMessage());
        }
    }
}