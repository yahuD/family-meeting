package com.ruoyi.app.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.FmFamilyMemberMapper;
import com.ruoyi.app.domain.FmFamilyMember;
import com.ruoyi.app.service.IFmFamilyMemberService;
import com.ruoyi.common.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 家庭成员信息Service业务层处理
 * 
 * @author 董巍
 * @date 2026-01-28
 */
@Service
public class FmFamilyMemberServiceImpl implements IFmFamilyMemberService 
{
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private FmFamilyMemberMapper fmFamilyMemberMapper;

    /**
     * 查询家庭成员信息
     * 
     * @param id 家庭成员信息主键
     * @return 家庭成员信息
     */
    @Override
    public FmFamilyMember selectFmFamilyMemberById(Long id)
    {
        return fmFamilyMemberMapper.selectFmFamilyMemberById(id);
    }

    /**
     * 查询家庭成员信息列表
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 家庭成员信息
     */
    @Override
    public List<FmFamilyMember> selectFmFamilyMemberList(FmFamilyMember fmFamilyMember)
    {
        return fmFamilyMemberMapper.selectFmFamilyMemberList(fmFamilyMember);
    }

    /**
     * 新增家庭成员信息
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 结果
     */
    @Override
    public int insertFmFamilyMember(FmFamilyMember fmFamilyMember)
    {
        fmFamilyMember.setCreateTime(new Date());
        fmFamilyMember.setUpdateTime(new Date());
        fmFamilyMember.setDelFlag("0");
        return fmFamilyMemberMapper.insertFmFamilyMember(fmFamilyMember);
    }

    /**
     * 修改家庭成员信息
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 结果
     */
    @Override
    public int updateFmFamilyMember(FmFamilyMember fmFamilyMember)
    {
        fmFamilyMember.setUpdateTime(new Date());
        return fmFamilyMemberMapper.updateFmFamilyMember(fmFamilyMember);
    }

    /**
     * 批量删除家庭成员信息
     * 
     * @param ids 需要删除的家庭成员信息主键
     * @return 结果
     */
    @Override
    public int deleteFmFamilyMemberByIds(Long[] ids)
    {
        return fmFamilyMemberMapper.deleteFmFamilyMemberByIds(ids);
    }

    /**
     * 删除家庭成员信息信息
     * 
     * @param id 家庭成员信息主键
     * @return 结果
     */
    @Override
    public int deleteFmFamilyMemberById(Long id)
    {
        return fmFamilyMemberMapper.deleteFmFamilyMemberById(id);
    }

    /**
     * 根据家庭ID查询家庭成员列表
     * 
     * @param familyId 家庭ID
     * @return 家庭成员列表
     */
    @Override
    public List<FmFamilyMember> selectFmFamilyMemberByFamilyId(Long familyId)
    {
        return fmFamilyMemberMapper.selectFmFamilyMemberByFamilyId(familyId);
    }

    /**
     * 根据用户ID查询家庭成员信息
     * 
     * @param userId 用户ID
     * @return 家庭成员信息
     */
    @Override
    public FmFamilyMember selectFmFamilyMemberByUserId(Long userId)
    {
        return fmFamilyMemberMapper.selectFmFamilyMemberByUserId(userId);
    }

    /**
     * 更新家庭成员为当前用户
     * 
     * @param fmFamilyMember 家庭成员信息
     * @return 结果
     */
    @Override
    public int updateFmFamilyMemberAsCurrentUser(FmFamilyMember fmFamilyMember)
    {
        fmFamilyMember.setUpdateTime(new Date());
        return fmFamilyMemberMapper.updateFmFamilyMemberAsCurrentUser(fmFamilyMember);
    }

    /**
     * 批量插入家庭成员信息
     * 
     * @param members 家庭成员列表
     * @return 结果
     */
    @Override
    public int batchInsertFmFamilyMember(List<FmFamilyMember> members)
    {
        try {
            return fmFamilyMemberMapper.batchInsertFmFamilyMember(members);
        } catch (Exception e) {
            logger.error("批量插入家庭成员失败", e);
            throw new ServiceException("批量插入家庭成员失败: " + e.getMessage());
        }
    }
}