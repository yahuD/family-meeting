package com.ruoyi.app.service;

import com.ruoyi.app.domain.FmGreetingCard;

/**
 * 问候卡片Service接口
 * 
 * @author 董巍
 * @date 2026-01-27
 */
public interface IFmGreetingCardService
{
    /**
     * 根据用户ID查询问候卡片
     * 
     * @param userId 用户ID
     * @return 问候卡片信息
     */
    public FmGreetingCard selectGreetingCardByUserId(Long userId);

    /**
     * 新增问候卡片
     * 
     * @param fmGreetingCard 问候卡片信息
     * @return 结果
     */
    public int insertGreetingCard(FmGreetingCard fmGreetingCard);

    /**
     * 修改问候卡片
     * 
     * @param fmGreetingCard 问候卡片信息
     * @return 结果
     */
    public int updateGreetingCard(FmGreetingCard fmGreetingCard);

    /**
     * 删除问候卡片
     * 
     * @param id 主键ID
     * @return 结果
     */
    public int deleteGreetingCardById(Long id);
}