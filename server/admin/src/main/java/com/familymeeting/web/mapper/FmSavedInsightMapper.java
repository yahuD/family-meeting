package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmSavedInsight;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 收藏洞察Mapper (fm_saved_insights)
 *
 * @author familymeeting
 */
@Mapper
public interface FmSavedInsightMapper {

    @Select("SELECT id, user_id, message_id, content, source, created_at FROM fm_saved_insights WHERE user_id = #{userId} ORDER BY created_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmSavedInsight> findByUserId(@Param("userId") Long userId);

    @Select("SELECT id, user_id, message_id, content, source, created_at FROM fm_saved_insights WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmSavedInsight findById(@Param("id") Long id);

    @Insert("INSERT INTO fm_saved_insights (user_id, message_id, content, source) VALUES (#{userId}, #{messageId}, #{content}, #{source})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmSavedInsight insight);

    @Delete("DELETE FROM fm_saved_insights WHERE id = #{id}")
    int delete(@Param("id") Long id);

    @Delete("DELETE FROM fm_saved_insights WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
