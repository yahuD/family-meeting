package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmUserChallenge;
import com.familymeeting.web.model.CategoryCount;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 用户挑战Mapper (fm_user_challenges)
 *
 * @author familymeeting
 */
@Mapper
public interface FmUserChallengeMapper {

    @Select("SELECT id, user_id, template_id, title, week_start, week_end, total_days, checked_days, status, ai_review, created_at FROM fm_user_challenges WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "template_id", property = "templateId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "week_end", property = "weekEnd"),
        @Result(column = "total_days", property = "totalDays"),
        @Result(column = "checked_days", property = "checkedDays"),
        @Result(column = "ai_review", property = "aiReview"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmUserChallenge findById(@Param("id") Long id);

    @Select("SELECT id, user_id, template_id, title, week_start, week_end, total_days, checked_days, status, ai_review, created_at FROM fm_user_challenges WHERE user_id = #{userId} AND status = 'active' AND week_start <= #{today} AND week_end >= #{today} LIMIT 1")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "template_id", property = "templateId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "week_end", property = "weekEnd"),
        @Result(column = "total_days", property = "totalDays"),
        @Result(column = "checked_days", property = "checkedDays"),
        @Result(column = "ai_review", property = "aiReview"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmUserChallenge findCurrentByUserId(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Select("SELECT id, user_id, template_id, title, week_start, week_end, total_days, checked_days, status, ai_review, created_at FROM fm_user_challenges WHERE user_id = #{userId} ORDER BY week_start DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "template_id", property = "templateId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "week_end", property = "weekEnd"),
        @Result(column = "total_days", property = "totalDays"),
        @Result(column = "checked_days", property = "checkedDays"),
        @Result(column = "ai_review", property = "aiReview"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmUserChallenge> findByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO fm_user_challenges (user_id, template_id, title, week_start, week_end, total_days, checked_days, status) VALUES (#{userId}, #{templateId}, #{title}, #{weekStart}, #{weekEnd}, #{totalDays}, #{checkedDays}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmUserChallenge challenge);

    @Update("UPDATE fm_user_challenges SET checked_days = #{checkedDays}, status = #{status}, ai_review = #{aiReview} WHERE id = #{id}")
    int update(FmUserChallenge challenge);

    @Select("SELECT uc.id, uc.user_id, uc.template_id, uc.title, uc.week_start, uc.week_end, uc.total_days, uc.checked_days, uc.status, uc.ai_review, uc.created_at FROM fm_user_challenges uc ORDER BY uc.week_start DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "template_id", property = "templateId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "week_end", property = "weekEnd"),
        @Result(column = "total_days", property = "totalDays"),
        @Result(column = "checked_days", property = "checkedDays"),
        @Result(column = "ai_review", property = "aiReview"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmUserChallenge> findAll();

    @Delete("DELETE FROM fm_user_challenges WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_user_challenges WHERE week_start <= CURDATE() AND week_end >= CURDATE()")
    long countThisWeek();

    @Select("SELECT t.category as name, COUNT(*) as count FROM fm_user_challenges uc JOIN fm_challenge_templates t ON uc.template_id = t.id GROUP BY t.category ORDER BY count DESC")
    @Results({
        @Result(column = "name", property = "name"),
        @Result(column = "count", property = "count")
    })
    List<CategoryCount> countByTemplateCategory();
}
