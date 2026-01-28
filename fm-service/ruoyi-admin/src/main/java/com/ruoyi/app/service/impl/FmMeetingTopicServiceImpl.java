package com.ruoyi.app.service.impl;

import java.util.ArrayList;
import java.util.List;
import com.ruoyi.app.domain.FmMeetingTopic;
import com.ruoyi.app.mapper.FmMeetingTopicMapper;
import com.ruoyi.app.service.IFmMeetingTopicService;
import com.ruoyi.common.core.text.Convert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 会议议题Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
@Service
public class FmMeetingTopicServiceImpl implements IFmMeetingTopicService
{
    @Autowired
    private FmMeetingTopicMapper fmMeetingTopicMapper;

    /**
     * 查询会议议题
     * 
     * @param id 会议议题主键
     * @return 会议议题
     */
    @Override
    public FmMeetingTopic selectFmMeetingTopicById(Long id)
    {
        return fmMeetingTopicMapper.selectFmMeetingTopicById(id);
    }

    /**
     * 查询会议议题列表
     * 
     * @param fmMeetingTopic 会议议题
     * @return 会议议题集合
     */
    @Override
    public List<FmMeetingTopic> selectFmMeetingTopicList(FmMeetingTopic fmMeetingTopic)
    {
        return fmMeetingTopicMapper.selectFmMeetingTopicList(fmMeetingTopic);
    }

    /**
     * 新增会议议题
     * 
     * @param fmMeetingTopic 会议议题
     * @return 结果
     */
    @Override
    public int insertFmMeetingTopic(FmMeetingTopic fmMeetingTopic)
    {
        return fmMeetingTopicMapper.insertFmMeetingTopic(fmMeetingTopic);
    }

    /**
     * 修改会议议题
     * 
     * @param fmMeetingTopic 会议议题
     * @return 结果
     */
    @Override
    public int updateFmMeetingTopic(FmMeetingTopic fmMeetingTopic)
    {
        return fmMeetingTopicMapper.updateFmMeetingTopic(fmMeetingTopic);
    }

    /**
     * 删除会议议题
     * 
     * @param id 会议议题主键
     * @return 结果
     */
    @Override
    public int deleteFmMeetingTopicById(Long id)
    {
        return fmMeetingTopicMapper.deleteFmMeetingTopicById(id);
    }

    /**
     * 批量删除会议议题
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    @Override
    public int deleteFmMeetingTopicByIds(Long[] ids)
    {
        return fmMeetingTopicMapper.deleteFmMeetingTopicByIds(ids);
    }

    /**
     * 获取热门议题
     * 
     * @param limit 限制数量
     * @return 议题列表
     */
    @Override
    public List<FmMeetingTopic> getHotTopics(Integer limit)
    {
        return fmMeetingTopicMapper.selectHotTopics(limit);
    }

    /**
     * 根据分类获取议题
     * 
     * @param category 分类
     * @param limit 限制数量
     * @return 议题列表
     */
    @Override
    public List<FmMeetingTopic> getTopicsByCategory(String category, Integer limit)
    {
        return fmMeetingTopicMapper.selectTopicsByCategory(category, limit);
    }

    /**
     * 获取智能推荐议题
     * 
     * @param childAge 孩子年龄
     * @param limit 限制数量
     * @return 议题列表
     */
    @Override
    public List<FmMeetingTopic> getRecommendedTopics(Integer childAge, Integer limit)
    {
        List<FmMeetingTopic> recommendedTopics = new ArrayList<>();
        
        // 根据孩子年龄推荐不同类型的议题
        if (childAge != null) {
            if (childAge <= 6) {
                // 幼儿推荐议题
                recommendedTopics.addAll(getTopicsByCategory("儿童教育", limit / 2));
                recommendedTopics.addAll(getTopicsByCategory("健康管理", limit / 2));
            } else if (childAge <= 12) {
                // 儿童推荐议题
                recommendedTopics.addAll(getTopicsByCategory("儿童教育", limit / 3));
                recommendedTopics.addAll(getTopicsByCategory("理财规划", limit / 3));
                recommendedTopics.addAll(getTopicsByCategory("健康管理", limit / 3));
            } else {
                // 青少年推荐议题
                recommendedTopics.addAll(getTopicsByCategory("理财规划", limit / 2));
                recommendedTopics.addAll(getTopicsByCategory("健康管理", limit / 2));
            }
        } else {
            // 默认推荐热门议题
            recommendedTopics.addAll(getHotTopics(limit));
        }
        
        // 限制返回数量
        if (recommendedTopics.size() > limit) {
            return recommendedTopics.subList(0, limit);
        }
        
        return recommendedTopics;
    }

    /**
     * 点赞议题
     * 
     * @param id 议题ID
     * @return 结果
     */
    @Override
    public int likeTopic(Long id)
    {
        FmMeetingTopic topic = selectFmMeetingTopicById(id);
        if (topic != null) {
            topic.setLikeCount(topic.getLikeCount() + 1);
            return updateFmMeetingTopic(topic);
        }
        return 0;
    }

    /**
     * 增加议题使用次数
     * 
     * @param id 议题ID
     * @return 结果
     */
    @Override
    public int useTopic(Long id)
    {
        FmMeetingTopic topic = selectFmMeetingTopicById(id);
        if (topic != null) {
            topic.setUsageCount(topic.getUsageCount() + 1);
            return updateFmMeetingTopic(topic);
        }
        return 0;
    }
}