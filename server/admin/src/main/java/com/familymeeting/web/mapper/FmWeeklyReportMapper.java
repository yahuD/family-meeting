package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmWeeklyReport;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 成长周报Mapper (fm_weekly_reports)
 *
 * @author familymeeting
 */
@Mapper
public interface FmWeeklyReportMapper {

    @Select("SELECT id, user_id, week_start, week_end, keywords, concerns_summary, observations_summary, ai_insight, weekly_tip, full_content, activity_count, status, is_manual, created_at FROM fm_weekly_reports WHERE user_id = #{userId} AND week_start = #{weekStart}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "week_end", property = "weekEnd"),
        @Result(column = "concerns_summary", property = "concernsSummary"),
        @Result(column = "observations_summary", property = "observationsSummary"),
        @Result(column = "ai_insight", property = "aiInsight"),
        @Result(column = "weekly_tip", property = "weeklyTip"),
        @Result(column = "full_content", property = "fullContent"),
        @Result(column = "activity_count", property = "activityCount"),
        @Result(column = "is_manual", property = "isManual"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmWeeklyReport findByUserAndWeek(@Param("userId") Long userId, @Param("weekStart") LocalDate weekStart);

    @Select("SELECT id, user_id, week_start, week_end, keywords, concerns_summary, observations_summary, ai_insight, weekly_tip, full_content, activity_count, status, is_manual, created_at FROM fm_weekly_reports WHERE user_id = #{userId} ORDER BY week_start DESC LIMIT #{limit} OFFSET #{offset}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "week_end", property = "weekEnd"),
        @Result(column = "concerns_summary", property = "concernsSummary"),
        @Result(column = "observations_summary", property = "observationsSummary"),
        @Result(column = "ai_insight", property = "aiInsight"),
        @Result(column = "weekly_tip", property = "weeklyTip"),
        @Result(column = "full_content", property = "fullContent"),
        @Result(column = "activity_count", property = "activityCount"),
        @Result(column = "is_manual", property = "isManual"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmWeeklyReport> findByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM fm_weekly_reports WHERE user_id = #{userId}")
    int countByUser(@Param("userId") Long userId);

    @Insert("INSERT INTO fm_weekly_reports (user_id, week_start, week_end, keywords, concerns_summary, observations_summary, ai_insight, weekly_tip, full_content, activity_count, status, is_manual) VALUES (#{userId}, #{weekStart}, #{weekEnd}, #{keywords}, #{concernsSummary}, #{observationsSummary}, #{aiInsight}, #{weeklyTip}, #{fullContent}, #{activityCount}, #{status}, #{isManual}) ON DUPLICATE KEY UPDATE keywords = VALUES(keywords), concerns_summary = VALUES(concerns_summary), observations_summary = VALUES(observations_summary), ai_insight = VALUES(ai_insight), weekly_tip = VALUES(weekly_tip), full_content = VALUES(full_content), activity_count = VALUES(activity_count), status = VALUES(status), is_manual = VALUES(is_manual)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int upsert(FmWeeklyReport report);

    @Update("UPDATE fm_weekly_reports SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT id FROM fm_weekly_reports WHERE id = #{id}")
    FmWeeklyReport findById(@Param("id") Long id);

    @Delete("DELETE FROM fm_weekly_reports WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
