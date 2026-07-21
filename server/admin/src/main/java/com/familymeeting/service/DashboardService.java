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

    @Autowired
    private com.familymeeting.web.mapper.FmAssessmentResultMapper fmAssessmentResultMapper;

    @Autowired
    private com.familymeeting.web.mapper.FmScenarioRecordMapper fmScenarioRecordMapper;

    @Autowired
    private com.familymeeting.web.mapper.FmStrategyCollectionMapper fmStrategyCollectionMapper;

    @Autowired
    private com.familymeeting.web.mapper.FmMatchRecordMapper fmMatchRecordMapper;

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

    /**
     * 父母型格仪表盘统计
     */
    public Map<String, Object> getParentTypeStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        int assessedUsers = fmAssessmentResultMapper.countDistinctUsers(
                AssessmentService.TYPE_PARENTING_STYLE);
        stats.put("assessedUsers", assessedUsers);

        // 风格分布
        List<Map<String, Object>> distribution =
                fmAssessmentResultMapper.countByStyle(AssessmentService.TYPE_PARENTING_STYLE);
        Map<String, String> labels = Map.of(
                "authoritative", "温暖引路型",
                "authoritarian", "规则掌舵型",
                "permissive", "自由暖阳型",
                "uninvolved", "从容放手型",
                "mixed", "灵活切换型");
        for (Map<String, Object> row : distribution) {
            Object style = row.get("style");
            String code = style == null ? "unknown" : style.toString();
            row.put("label", labels.getOrDefault(code, code));
        }
        stats.put("styleDistribution", distribution);

        stats.put("totalScenarioRecords", fmScenarioRecordMapper.countAll());
        stats.put("totalStrategyCollections", fmStrategyCollectionMapper.countAll());
        stats.put("totalMatchedPairs", fmMatchRecordMapper.countMatched());

        return stats;
    }
}
