package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.FmUser;

/**
 * 用户信息Mapper接口
 * 
 * @author 董巍
 * @date 2026-01-27
 */
public interface FmUserMapper 
{
    /**
     * 查询用户信息
     * 
     * @param userId 用户信息主键
     * @return 用户信息
     */
    public FmUser selectFmUserByUserId(Long userId);

    /**
     * 查询用户信息列表
     * 
     * @param fmUser 用户信息
     * @return 用户信息集合
     */
    public List<FmUser> selectFmUserList(FmUser fmUser);

    /**
     * 新增用户信息
     * 
     * @param fmUser 用户信息
     * @return 结果
     */
    public int insertFmUser(FmUser fmUser);

    /**
     * 修改用户信息
     * 
     * @param fmUser 用户信息
     * @return 结果
     */
    public int updateFmUser(FmUser fmUser);

    /**
     * 删除用户信息
     * 
     * @param userId 用户信息主键
     * @return 结果
     */
    public int deleteFmUserByUserId(Long userId);

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFmUserByUserIds(Long[] userIds);

    /**
     * 根据openid查询用户信息
     * 
     * @param openid 用户openid
     * @return 用户信息
     */
    FmUser getUserByOpenid(String openid);
}
