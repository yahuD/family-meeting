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

    @Autowired
    private com.familymeeting.web.mapper.FmMessageFeedbackMapper fmMessageFeedbackMapper;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 基础统计
        stats.put("totalUsers", fmUserMapper.countAll());
        stats.put("todayChats", fmConversationMapper.countTodayActive());
        stats.put("weeklyObservations", fmChildObservationMapper.countThisWeek());

        // 近7天对话趋势
        List<DailyCount> dailyConversations = fmConversationMapper.countDailyForLast7Days();
        stats.put("dailyConversations", dailyConversations);

        // 观察记录心情分布
        List<CategoryCount> moodDistribution = fmChildObservationMapper.countByMood();
        stats.put("moodDistribution", moodDistribution);

        // 近7天每日观察记录
        List<DailyCount> dailyObservations = fmChildObservationMapper.countDailyForLast7Days();
        stats.put("dailyObservations", dailyObservations);

        // AI 反馈统计 (PRD P0-1 管理端)
        List<Map<String, Object>> feedbackCounts = fmMessageFeedbackMapper.countByFeedback(30);
        long positive = 0, negative = 0;
        for (Map<String, Object> row : feedbackCounts) {
            String fb = (String) row.get("feedback");
            long cnt = ((Number) row.get("cnt")).longValue();
            if ("positive".equals(fb)) positive = cnt;
            else if ("negative".equals(fb)) negative = cnt;
        }
        Map<String, Object> feedbackStats = new LinkedHashMap<>();
        feedbackStats.put("positive", positive);
        feedbackStats.put("negative", negative);
        feedbackStats.put("total", positive + negative);
        stats.put("feedbackStats", feedbackStats);

        return stats;
    }
}
