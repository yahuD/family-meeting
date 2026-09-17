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

    @Select("SELECT id, user_id, profile_json, version, last_extract_status, last_extract_at, last_extract_error, " +
            "created_at, updated_at FROM ai_user_profile WHERE user_id = #{userId}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "profile_json", property = "profileJson"),
        @Result(column = "last_extract_status", property = "lastExtractStatus"),
        @Result(column = "last_extract_at", property = "lastExtractAt"),
        @Result(column = "last_extract_error", property = "lastExtractError"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    AiUserProfile findByUserId(@Param("userId") Long userId);

    /**
     * 记录最近一次画像提取状态。行不存在时创建空画像占位行（profile_json='{}'），
     * 使"提取失败/无信息可提取"与"从未提取过"在管理端可区分。
     */
    @Insert("INSERT INTO ai_user_profile (user_id, profile_json, version, last_extract_status, last_extract_at, last_extract_error) " +
            "VALUES (#{userId}, '{}', 0, #{status}, NOW(), #{error}) " +
            "ON DUPLICATE KEY UPDATE last_extract_status = #{status}, last_extract_at = NOW(), last_extract_error = #{error}")
    int upsertExtractStatus(@Param("userId") Long userId, @Param("status") String status,
                             @Param("error") String error);

    @Insert("INSERT INTO ai_user_profile (user_id, profile_json, version) VALUES (#{userId}, #{profileJson}, #{version})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiUserProfile profile);

    @Update("UPDATE ai_user_profile SET profile_json = #{profileJson}, version = #{version} WHERE user_id = #{userId}")
    int update(AiUserProfile profile);

    @Delete("DELETE FROM ai_user_profile WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
