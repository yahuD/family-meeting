package com.ruoyi.app.service.impl;

import com.ruoyi.app.domain.FmGreetingCard;
import com.ruoyi.app.mapper.FmGreetingCardMapper;
import com.ruoyi.app.service.IFmGreetingCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问候卡片Service实现类
 * 
 * @author 董巍
 * @date 2026-01-27
 */
@Service
public class FmGreetingCardServiceImpl implements IFmGreetingCardService
{
    @Autowired
    private FmGreetingCardMapper fmGreetingCardMapper;

    /**
     * 根据用户ID查询问候卡片
     */
    @Override
    public FmGreetingCard selectGreetingCardByUserId(Long userId)
    {
        return fmGreetingCardMapper.selectGreetingCardByUserId(userId);
    }

    /**
     * 新增问候卡片
     */
    @Override
    public int insertGreetingCard(FmGreetingCard fmGreetingCard)
    {
        return fmGreetingCardMapper.insertGreetingCard(fmGreetingCard);
    }

    /**
     * 修改问候卡片
     */
    @Override
    public int updateGreetingCard(FmGreetingCard fmGreetingCard)
    {
        return fmGreetingCardMapper.updateGreetingCard(fmGreetingCard);
    }

    /**
     * 删除问候卡片
     */
    @Override
    public int deleteGreetingCardById(Long id)
    {
        return fmGreetingCardMapper.deleteGreetingCardById(id);
    }
}