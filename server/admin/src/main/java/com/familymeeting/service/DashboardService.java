package com.familymeeting.service;

import com.familymeeting.web.mapper.FmChildObservationMapper;
import com.familymeeting.web.mapper.FmConversationMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.model.CategoryCount;
import com.familymeeting.web.model.DailyCount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计服务
 */
@Service
public class DashboardService {

    @Autowired
    private FmUserMapper fmUserMapper;

    @Autowired
    private FmConversationMapper fmConversationMapper;

    @Autowired
    private FmChildObservationMapper fmChildObservationMapper;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 基础统计
        stats.put("totalUsers", fmUserMapper.countAll());
        stats.put("todayChats", fmConversationMapper.countTodayActive());
        stats.put("weeklyObservations", fmChildObservationMapper.countThisWeek());
        stats.put("totalObservations", fmChildObservationMapper.countAll());

        // 近7天对话趋势
        List<DailyCount> dailyConversations = fmConversationMapper.countDailyForLast7Days();
        stats.put("dailyConversations", dailyConversations);

        // 观察记录心情分布
        List<CategoryCount> moodDistribution = fmChildObservationMapper.countByMood();
        stats.put("moodDistribution", moodDistribution);

        // 近7天每日观察记录
        List<DailyCount> dailyObservations = fmChildObservationMapper.countDailyForLast7Days();
        stats.put("dailyObservations", dailyObservations);

        return stats;
    }
}
