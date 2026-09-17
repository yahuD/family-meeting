package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmChatFailure;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * AI 对话失败留痕 Mapper (fm_chat_failures)
 *
 * @author familymeeting
 */
@Mapper
public interface FmChatFailureMapper {

    @Insert("INSERT INTO fm_chat_failures (user_id, scenario_id, child_age, stage, error) " +
            "VALUES (#{userId}, #{scenarioId}, #{childAge}, #{stage}, #{error})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmChatFailure failure);

    @Select("SELECT id, user_id, scenario_id, child_age, stage, error, created_at " +
            "FROM fm_chat_failures WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "scenario_id", property = "scenarioId"),
        @Result(column = "child_age", property = "childAge"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChatFailure> findRecentByUserId(@Param("userId") Long userId, @Param("limit") int limit);
}
