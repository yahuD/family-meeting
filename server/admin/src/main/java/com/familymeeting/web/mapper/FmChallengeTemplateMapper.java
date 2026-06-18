package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmChallengeTemplate;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 挑战模板Mapper (fm_challenge_templates)
 *
 * @author familymeeting
 */
@Mapper
public interface FmChallengeTemplateMapper {

    @Select("SELECT id, title, description, category, difficulty, age_range_min, age_range_max, sort_order, status, created_at FROM fm_challenge_templates WHERE status = 'active' ORDER BY sort_order ASC")
    @Results({
        @Result(column = "age_range_min", property = "ageRangeMin"),
        @Result(column = "age_range_max", property = "ageRangeMax"),
        @Result(column = "sort_order", property = "sortOrder"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChallengeTemplate> findActive();

    @Select("SELECT id, title, description, category, difficulty, age_range_min, age_range_max, sort_order, status, created_at FROM fm_challenge_templates WHERE id = #{id}")
    @Results({
        @Result(column = "age_range_min", property = "ageRangeMin"),
        @Result(column = "age_range_max", property = "ageRangeMax"),
        @Result(column = "sort_order", property = "sortOrder"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmChallengeTemplate findById(@Param("id") Long id);

    @Select("SELECT id, title, description, category, difficulty, age_range_min, age_range_max, sort_order, status, created_at FROM fm_challenge_templates ORDER BY sort_order ASC")
    @Results({
        @Result(column = "age_range_min", property = "ageRangeMin"),
        @Result(column = "age_range_max", property = "ageRangeMax"),
        @Result(column = "sort_order", property = "sortOrder"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChallengeTemplate> findAll();

    @Insert("INSERT INTO fm_challenge_templates (title, description, category, difficulty, age_range_min, age_range_max, sort_order, status) VALUES (#{title}, #{description}, #{category}, #{difficulty}, #{ageRangeMin}, #{ageRangeMax}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmChallengeTemplate template);

    @Update("UPDATE fm_challenge_templates SET title = #{title}, description = #{description}, category = #{category}, difficulty = #{difficulty}, age_range_min = #{ageRangeMin}, age_range_max = #{ageRangeMax}, sort_order = #{sortOrder}, status = #{status} WHERE id = #{id}")
    int update(FmChallengeTemplate template);

    @Delete("DELETE FROM fm_challenge_templates WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
