package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.FmMeetingTopic;

/**
 * 会议议题Mapper接口
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public interface FmMeetingTopicMapper
{
    /**
     * 查询会议议题
     * 
     * @param id 会议议题主键
     * @return 会议议题
     */
    public FmMeetingTopic selectFmMeetingTopicById(Long id);

    /**
     * 查询会议议题列表
     * 
     * @param fmMeetingTopic 会议议题
     * @return 会议议题集合
     */
    public List<FmMeetingTopic> selectFmMeetingTopicList(FmMeetingTopic fmMeetingTopic);

    /**
     * 新增会议议题
     * 
     * @param fmMeetingTopic 会议议题
     * @return 结果
     */
    public int insertFmMeetingTopic(FmMeetingTopic fmMeetingTopic);

    /**
     * 修改会议议题
     * 
     * @param fmMeetingTopic 会议议题
     * @return 结果
     */
    public int updateFmMeetingTopic(FmMeetingTopic fmMeetingTopic);

    /**
     * 删除会议议题
     * 
     * @param id 会议议题主键
     * @return 结果
     */
    public int deleteFmMeetingTopicById(Long id);

    /**
     * 批量删除会议议题
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFmMeetingTopicByIds(Long[] ids);

    /**
     * 查询热门议题
     * 
     * @param limit 限制数量
     * @return 议题列表
     */
    public List<FmMeetingTopic> selectHotTopics(Integer limit);

    /**
     * 根据分类查询议题
     * 
     * @param category 分类
     * @param limit 限制数量
     * @return 议题列表
     */
    public List<FmMeetingTopic> selectTopicsByCategory(String category, Integer limit);
}