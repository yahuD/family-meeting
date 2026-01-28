package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.FmMeeting;

/**
 * 会议Mapper接口
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public interface FmMeetingMapper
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
}