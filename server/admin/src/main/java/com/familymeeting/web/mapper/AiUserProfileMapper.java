package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.AiUserProfile;
import org.apache.ibatis.annotations.*;

/**
 * AI用户画像Mapper (ai_user_profile)
 *
 * @author familymeeting
 */
@Mapper
public interface AiUserProfileMapper {

    @Select("SELECT id, user_id, profile_json, version, created_at, updated_at FROM ai_user_profile WHERE user_id = #{userId}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "profile_json", property = "profileJson"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    AiUserProfile findByUserId(@Param("userId") Long userId);

    @Insert("INSERT INTO ai_user_profile (user_id, profile_json, version) VALUES (#{userId}, #{profileJson}, #{version})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiUserProfile profile);

    @Update("UPDATE ai_user_profile SET profile_json = #{profileJson}, version = #{version} WHERE user_id = #{userId}")
    int update(AiUserProfile profile);

    @Delete("DELETE FROM ai_user_profile WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
