package com.ruoyi.app.service.impl;

import java.util.List;
import com.ruoyi.app.domain.FmMeeting;
import com.ruoyi.app.mapper.FmMeetingMapper;
import com.ruoyi.app.service.IFmMeetingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 会议Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
@Service
public class FmMeetingServiceImpl implements IFmMeetingService
{
    @Autowired
    private FmMeetingMapper fmMeetingMapper;

    /**
     * 查询会议
     * 
     * @param id 会议主键
     * @return 会议
     */
    @Override
    public FmMeeting selectFmMeetingById(Long id)
    {
        return fmMeetingMapper.selectFmMeetingById(id);
    }

    /**
     * 查询会议列表
     * 
     * @param fmMeeting 会议
     * @return 会议集合
     */
    @Override
    public List<FmMeeting> selectFmMeetingList(FmMeeting fmMeeting)
    {
        return fmMeetingMapper.selectFmMeetingList(fmMeeting);
    }

    /**
     * 新增会议
     * 
     * @param fmMeeting 会议
     * @return 结果
     */
    @Override
    public int insertFmMeeting(FmMeeting fmMeeting)
    {
        return fmMeetingMapper.insertFmMeeting(fmMeeting);
    }

    /**
     * 修改会议
     * 
     * @param fmMeeting 会议
     * @return 结果
     */
    @Override
    public int updateFmMeeting(FmMeeting fmMeeting)
    {
        return fmMeetingMapper.updateFmMeeting(fmMeeting);
    }

    /**
     * 删除会议
     * 
     * @param id 会议主键
     * @return 结果
     */
    @Override
    public int deleteFmMeetingById(Long id)
    {
        return fmMeetingMapper.deleteFmMeetingById(id);
    }

    /**
     * 批量删除会议
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    @Override
    public int deleteFmMeetingByIds(Long[] ids)
    {
        return fmMeetingMapper.deleteFmMeetingByIds(ids);
    }

    /**
     * 根据家庭ID查询会议
     * 
     * @param familyId 家庭ID
     * @return 会议列表
     */
    @Override
    public List<FmMeeting> selectFmMeetingByFamilyId(Long familyId)
    {
        return fmMeetingMapper.selectFmMeetingByFamilyId(familyId);
    }

    /**
     * 查询即将到来的会议
     * 
     * @param familyId 家庭ID
     * @return 会议列表
     */
    @Override
    public List<FmMeeting> selectUpcomingMeetings(Long familyId)
    {
        return fmMeetingMapper.selectUpcomingMeetings(familyId);
    }

    /**
     * 查询已完成的会议
     * 
     * @param familyId 家庭ID
     * @param limit 限制数量
     * @return 会议列表
     */
    @Override
    public List<FmMeeting> selectCompletedMeetings(Long familyId, Integer limit)
    {
        return fmMeetingMapper.selectCompletedMeetings(familyId, limit);
    }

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
    @Override
    public FmMeeting createMeeting(Long familyId, String title, String date, String time, String location, String members, String topics, String decisions, String inspirations, String duration)
    {
        FmMeeting meeting = new FmMeeting();
        meeting.setFamilyId(familyId);
        meeting.setTitle(title);
        meeting.setDate(date);
        meeting.setTime(time);
        meeting.setLocation(location);
        meeting.setMembers(members);
        meeting.setTopics(topics);
        meeting.setDecisions(decisions);
        meeting.setInspirations(inspirations);
        meeting.setDuration(duration);
        meeting.setStatus("completed"); // 直接标记为已完成
        
        int result = insertFmMeeting(meeting);
        if (result > 0) {
            return meeting;
        }
        
        return null;
    }

    /**
     * 完成会议
     * 
     * @param meetingId 会议ID
     * @param summary 会议纪要
     * @param decisions 会议决议（JSON）
     * @param duration 会议时长
     * @return 结果
     */
    @Override
    public int completeMeeting(Long meetingId, String summary, String decisions, String duration)
    {
        FmMeeting meeting = selectFmMeetingById(meetingId);
        if (meeting != null) {
            meeting.setStatus("completed");
            meeting.setSummary(summary);
            meeting.setDecisions(decisions);
            meeting.setDuration(duration);
            return updateFmMeeting(meeting);
        }
        return 0;
    }
}