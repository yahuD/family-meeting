package com.ruoyi.app.service;

import java.util.List;
import com.ruoyi.app.domain.FmMeeting;

/**
 * 会议Service接口
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public interface IFmMeetingService
{
    /**
     * 查询会议
     * 
     * @param id 会议主键
     * @return 会议
     */
    public FmMeeting selectFmMeetingById(Long id);

    /**
     * 查询会议列表
     * 
     * @param fmMeeting 会议
     * @return 会议集合
     */
    public List<FmMeeting> selectFmMeetingList(FmMeeting fmMeeting);

    /**
     * 新增会议
     * 
     * @param fmMeeting 会议
     * @return 结果
     */
    public int insertFmMeeting(FmMeeting fmMeeting);

    /**
     * 修改会议
     * 
     * @param fmMeeting 会议
     * @return 结果
     */
    public int updateFmMeeting(FmMeeting fmMeeting);

    /**
     * 删除会议
     * 
     * @param id 会议主键
     * @return 结果
     */
    public int deleteFmMeetingById(Long id);

    /**
     * 批量删除会议
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFmMeetingByIds(Long[] ids);

    /**
     * 根据家庭ID查询会议
     * 
     * @param familyId 家庭ID
     * @return 会议列表
     */
    public List<FmMeeting> selectFmMeetingByFamilyId(Long familyId);

    /**
     * 查询即将到来的会议
     * 
     * @param familyId 家庭ID
     * @return 会议列表
     */
    public List<FmMeeting> selectUpcomingMeetings(Long familyId);

    /**
     * 查询已完成的会议
     * 
     * @param familyId 家庭ID
     * @param limit 限制数量
     * @return 会议列表
     */
    public List<FmMeeting> selectCompletedMeetings(Long familyId, Integer limit);

    /**
     * 创建会议
     * 
     * @param familyId 家庭ID
     * @param title 会议标题
     * @param date 会议日期
     * @param time 会议时间
     * @param location 会议地点
     * @param members 参会成员（JSON）
     * @param topics 会议议题（JSON）
     * @param decisions 会议决议（JSON）
     * @param inspirations 会议灵感（JSON）
     * @param duration 会议时长
     * @return 会议
     */
    public FmMeeting createMeeting(Long familyId, String title, String date, String time, String location, String members, String topics, String decisions, String inspirations, String duration);

    /**
     * 完成会议
     * 
     * @param meetingId 会议ID
     * @param summary 会议纪要
     * @param decisions 会议决议（JSON）
     * @param duration 会议时长
     * @return 结果
     */
    public int completeMeeting(Long meetingId, String summary, String decisions, String duration);
}