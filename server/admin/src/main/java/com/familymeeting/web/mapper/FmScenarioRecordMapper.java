package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmScenarioRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 场景训练记录 Mapper
 *
 * @author familymeeting
 */
@Mapper
public interface FmScenarioRecordMapper {

    @Insert("INSERT INTO fm_scenario_records (user_id, scenario_id, scenario_title, scenario_category, selected_option, feedback_summary, feedback_detail, age_bucket) " +
        "VALUES (#{userId}, #{scenarioId}, #{scenarioTitle}, #{scenarioCategory}, #{selectedOption}, #{feedbackSummary}, #{feedbackDetail}, #{ageBucket})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmScenarioRecord record);

    @Select("SELECT id, user_id, scenario_id, scenario_title, scenario_category, selected_option, feedback_summary, feedback_detail, age_bucket, created_at " +
        "FROM fm_scenario_records WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "scenario_id", property = "scenarioId"),
        @Result(column = "scenario_title", property = "scenarioTitle"),
        @Result(column = "scenario_category", property = "scenarioCategory"),
        @Result(column = "selected_option", property = "selectedOption"),
        @Result(column = "feedback_summary", property = "feedbackSummary"),
        @Result(column = "feedback_detail", property = "feedbackDetail"),
        @Result(column = "age_bucket", property = "ageBucket"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmScenarioRecord findById(@Param("id") Long id);

    @Select("SELECT id, user_id, scenario_id, scenario_title, scenario_category, selected_option, feedback_summary, feedback_detail, age_bucket, created_at " +
        "FROM fm_scenario_records WHERE user_id = #{userId} AND scenario_id = #{scenarioId} ORDER BY id DESC LIMIT 1")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "scenario_id", property = "scenarioId"),
        @Result(column = "scenario_title", property = "scenarioTitle"),
        @Result(column = "scenario_category", property = "scenarioCategory"),
        @Result(column = "selected_option", property = "selectedOption"),
        @Result(column = "feedback_summary", property = "feedbackSummary"),
        @Result(column = "feedback_detail", property = "feedbackDetail"),
        @Result(column = "age_bucket", property = "ageBucket"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmScenarioRecord findLatestByUserAndScenario(@Param("userId") Long userId, @Param("scenarioId") String scenarioId);

    @Select("SELECT id, user_id, scenario_id, scenario_title, scenario_category, selected_option, feedback_summary, feedback_detail, age_bucket, created_at " +
        "FROM fm_scenario_records WHERE user_id = #{userId} AND created_at >= #{since} ORDER BY created_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "scenario_id", property = "scenarioId"),
        @Result(column = "scenario_title", property = "scenarioTitle"),
        @Result(column = "scenario_category", property = "scenarioCategory"),
        @Result(column = "selected_option", property = "selectedOption"),
        @Result(column = "feedback_summary", property = "feedbackSummary"),
        @Result(column = "feedback_detail", property = "feedbackDetail"),
        @Result(column = "age_bucket", property = "ageBucket"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmScenarioRecord> findByUserSince(@Param("userId") Long userId, @Param("since") String since);

    @Select("SELECT COUNT(*) FROM fm_scenario_records WHERE user_id = #{userId} AND scenario_id = #{scenarioId}")
    int countByUserAndScenario(@Param("userId") Long userId, @Param("scenarioId") String scenarioId);

    @Delete("DELETE FROM fm_scenario_records WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_scenario_records")
    long countAll();

    // ── 管理端查询 ──

    @Select("<script>" +
        "SELECT r.id, r.user_id, r.scenario_id, r.scenario_title, r.scenario_category, r.selected_option, " +
        "r.feedback_summary, r.feedback_detail, r.age_bucket, r.created_at, u.nickname " +
        "FROM fm_scenario_records r LEFT JOIN fm_users u ON r.user_id = u.id " +
        "<where>" +
        "<if test='category != null and category != \"\"'>AND r.scenario_category = #{category}</if>" +
        "<if test='userId != null'>AND r.user_id = #{userId}</if>" +
        "</where>" +
        "ORDER BY r.created_at DESC" +
        "</script>")
    List<Map<String, Object>> findAllForAdmin(@Param("category") String category, @Param("userId") Long userId);

    @Select("SELECT scenario_category, COUNT(*) AS cnt FROM fm_scenario_records GROUP BY scenario_category")
    List<Map<String, Object>> countByCategory();

    @Select("SELECT COUNT(DISTINCT user_id) FROM fm_scenario_records")
    long countDistinctUsers();
}
