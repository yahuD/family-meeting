package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmStyleDiary;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 风格日记 Mapper
 */
@Mapper
public interface FmStyleDiaryMapper {

    @Insert("INSERT INTO fm_style_diary (user_id, week_start, diary_text, total_scenes, total_collections, tried_strategies) " +
        "VALUES (#{userId}, #{weekStart}, #{diaryText}, #{totalScenes}, #{totalCollections}, #{triedStrategies}) " +
        "ON DUPLICATE KEY UPDATE diary_text = VALUES(diary_text), " +
        "total_scenes = VALUES(total_scenes), total_collections = VALUES(total_collections), " +
        "tried_strategies = VALUES(tried_strategies)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int upsert(FmStyleDiary diary);

    @Select("SELECT id, user_id, week_start, diary_text, total_scenes, total_collections, tried_strategies, created_at, updated_at " +
        "FROM fm_style_diary WHERE user_id = #{userId} AND week_start = #{weekStart}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "diary_text", property = "diaryText"),
        @Result(column = "total_scenes", property = "totalScenes"),
        @Result(column = "total_collections", property = "totalCollections"),
        @Result(column = "tried_strategies", property = "triedStrategies"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmStyleDiary findByUserAndWeek(@Param("userId") Long userId, @Param("weekStart") LocalDate weekStart);

    @Select("SELECT id, user_id, week_start, diary_text, total_scenes, total_collections, tried_strategies, created_at, updated_at " +
        "FROM fm_style_diary WHERE user_id = #{userId} ORDER BY week_start DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "week_start", property = "weekStart"),
        @Result(column = "diary_text", property = "diaryText"),
        @Result(column = "total_scenes", property = "totalScenes"),
        @Result(column = "total_collections", property = "totalCollections"),
        @Result(column = "tried_strategies", property = "triedStrategies"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<FmStyleDiary> findByUser(@Param("userId") Long userId);

    @Delete("DELETE FROM fm_style_diary WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_style_diary")
    long countAll();
}
