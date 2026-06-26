package com.familymeeting.service;

import com.familymeeting.web.mapper.*;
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
    private FmUserChallengeMapper fmUserChallengeMapper;

    @Autowired
    private FmChallengeTemplateMapper fmChallengeTemplateMapper;

    @Autowired
    private FmChallengeCheckinMapper fmChallengeCheckinMapper;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 基础统计
        stats.put("totalUsers", fmUserMapper.countAll());
        stats.put("todayChats", fmConversationMapper.countTodayActive());
        stats.put("weeklyChallenges", fmUserChallengeMapper.countThisWeek());
        stats.put("totalTemplates", fmChallengeTemplateMapper.findAll().size());

        // 近7天对话趋势
        List<DailyCount> dailyConversations = fmConversationMapper.countDailyForLast7Days();
        stats.put("dailyConversations", dailyConversations);

        // 近7天活跃用户趋势
        long todayActiveUsers = fmConversationMapper.countTodayActiveUsers();
        stats.put("todayActiveUsers", todayActiveUsers);

        // 挑战模板使用分布
        List<CategoryCount> templateDistribution = fmUserChallengeMapper.countByTemplateCategory();
        stats.put("templateDistribution", templateDistribution);

        // 本周每日打卡统计
        List<DailyCount> dailyCheckins = fmChallengeCheckinMapper.countDailyForLast7Days();
        stats.put("dailyCheckins", dailyCheckins);

        return stats;
    }
}
