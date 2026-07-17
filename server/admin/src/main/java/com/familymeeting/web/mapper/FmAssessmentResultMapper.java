package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmAssessmentResult;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 用户自助测评结果 Mapper
 */
@Mapper
public interface FmAssessmentResultMapper {

    @Insert("INSERT INTO fm_assessment_results (user_id, assessment_type, assessment_version, answers_json, scores_json, primary_style, secondary_style) " +
        "VALUES (#{userId}, #{assessmentType}, #{assessmentVersion}, #{answersJson}, #{scoresJson}, #{primaryStyle}, #{secondaryStyle})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmAssessmentResult result);

    @Select("SELECT id, user_id, assessment_type, assessment_version, answers_json, scores_json, primary_style, secondary_style, created_at " +
        "FROM fm_assessment_results WHERE user_id = #{userId} AND assessment_type = #{type} ORDER BY id DESC LIMIT 1")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "assessment_type", property = "assessmentType"),
        @Result(column = "assessment_version", property = "assessmentVersion"),
        @Result(column = "answers_json", property = "answersJson"),
        @Result(column = "scores_json", property = "scoresJson"),
        @Result(column = "primary_style", property = "primaryStyle"),
        @Result(column = "secondary_style", property = "secondaryStyle"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmAssessmentResult findLatestByUserAndType(@Param("userId") Long userId, @Param("type") String type);

    @Select("SELECT COUNT(*) FROM fm_assessment_results WHERE user_id = #{userId} AND assessment_type = #{type}")
    int countByUserAndType(@Param("userId") Long userId, @Param("type") String type);

    @Select("<script>" +
        "SELECT t.user_id, t.primary_style FROM fm_assessment_results t " +
        "JOIN (SELECT user_id, MAX(id) AS mid FROM fm_assessment_results " +
        "WHERE assessment_type = #{type} AND user_id IN " +
        "<foreach collection='userIds' item='uid' open='(' separator=',' close=')'>#{uid}</foreach>" +
        " GROUP BY user_id) m ON t.id = m.mid" +
        "</script>")
    List<Map<String, Object>> findLatestStylesByUserIds(@Param("userIds") List<Long> userIds, @Param("type") String type);

    @Delete("DELETE FROM fm_assessment_results WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
