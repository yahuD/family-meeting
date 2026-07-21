package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmStrategyCollection;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 策略收藏 Mapper
 *
 * @author familymeeting
 */
@Mapper
public interface FmStrategyCollectionMapper {

    @Insert("INSERT INTO fm_strategy_collections (user_id, scenario_record_id, strategy_title, strategy_content, category, tried) " +
        "VALUES (#{userId}, #{scenarioRecordId}, #{strategyTitle}, #{strategyContent}, #{category}, #{tried})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmStrategyCollection collection);

    @Select("SELECT id, user_id, scenario_record_id, strategy_title, strategy_content, category, tried, created_at " +
        "FROM fm_strategy_collections WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "scenario_record_id", property = "scenarioRecordId"),
        @Result(column = "strategy_title", property = "strategyTitle"),
        @Result(column = "strategy_content", property = "strategyContent"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmStrategyCollection findById(@Param("id") Long id);

    @Select("<script>SELECT id, user_id, scenario_record_id, strategy_title, strategy_content, category, tried, created_at " +
        "FROM fm_strategy_collections WHERE user_id = #{userId} " +
        "<if test='category != null and category != \"\"'>AND category = #{category} </if>" +
        "ORDER BY id DESC</script>")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "scenario_record_id", property = "scenarioRecordId"),
        @Result(column = "strategy_title", property = "strategyTitle"),
        @Result(column = "strategy_content", property = "strategyContent"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmStrategyCollection> findByUser(@Param("userId") Long userId, @Param("category") String category);

    @Update("UPDATE fm_strategy_collections SET tried = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markTried(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM fm_strategy_collections WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_strategy_collections")
    long countAll();
}
