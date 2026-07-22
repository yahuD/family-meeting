package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmMatchRecord;
import org.apache.ibatis.annotations.*;

/**
 * 双人匹配记录 Mapper
 *
 * @author familymeeting
 */
@Mapper
public interface FmMatchRecordMapper {

    @Insert("INSERT INTO fm_match_records (invite_code, user_a_id, user_b_id, user_a_style, user_b_style, match_report, status) " +
        "VALUES (#{inviteCode}, #{userAId}, #{userBId}, #{userAStyle}, #{userBStyle}, #{matchReport}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmMatchRecord record);

    @Select("SELECT id, invite_code, user_a_id, user_b_id, user_a_style, user_b_style, match_report, status, created_at, matched_at " +
        "FROM fm_match_records WHERE id = #{id}")
    @Results({
        @Result(column = "invite_code", property = "inviteCode"),
        @Result(column = "user_a_id", property = "userAId"),
        @Result(column = "user_b_id", property = "userBId"),
        @Result(column = "user_a_style", property = "userAStyle"),
        @Result(column = "user_b_style", property = "userBStyle"),
        @Result(column = "match_report", property = "matchReport"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "matched_at", property = "matchedAt")
    })
    FmMatchRecord findById(@Param("id") Long id);

    @Select("SELECT id, invite_code, user_a_id, user_b_id, user_a_style, user_b_style, match_report, status, created_at, matched_at " +
        "FROM fm_match_records WHERE invite_code = #{inviteCode}")
    @Results({
        @Result(column = "invite_code", property = "inviteCode"),
        @Result(column = "user_a_id", property = "userAId"),
        @Result(column = "user_b_id", property = "userBId"),
        @Result(column = "user_a_style", property = "userAStyle"),
        @Result(column = "user_b_style", property = "userBStyle"),
        @Result(column = "match_report", property = "matchReport"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "matched_at", property = "matchedAt")
    })
    FmMatchRecord findByInviteCode(@Param("inviteCode") String inviteCode);

    @Update("UPDATE fm_match_records SET user_b_id = #{userBId}, user_b_style = #{userBStyle}, status = 'matched', matched_at = NOW() " +
        "WHERE id = #{id} AND status = 'pending'")
    int match(@Param("id") Long id, @Param("userBId") Long userBId, @Param("userBStyle") String userBStyle);

    @Update("UPDATE fm_match_records SET match_report = #{matchReport} WHERE id = #{id}")
    int updateReport(@Param("id") Long id, @Param("matchReport") String matchReport);

    @Delete("DELETE FROM fm_match_records WHERE user_a_id = #{userId} OR user_b_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_match_records WHERE status = 'matched'")
    long countMatched();

    @Select("SELECT id, invite_code, user_a_id, user_b_id, user_a_style, user_b_style, match_report, status, created_at, matched_at " +
        "FROM fm_match_records WHERE (user_a_id = #{userId} OR user_b_id = #{userId}) AND status = 'matched' ORDER BY matched_at DESC LIMIT 1")
    @Results({
        @Result(column = "invite_code", property = "inviteCode"),
        @Result(column = "user_a_id", property = "userAId"),
        @Result(column = "user_b_id", property = "userBId"),
        @Result(column = "user_a_style", property = "userAStyle"),
        @Result(column = "user_b_style", property = "userBStyle"),
        @Result(column = "match_report", property = "matchReport"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "matched_at", property = "matchedAt")
    })
    FmMatchRecord findMatchedByUserId(@Param("userId") Long userId);

    @Select("SELECT id, invite_code, user_a_id, user_b_id, user_a_style, user_b_style, match_report, status, created_at, matched_at " +
        "FROM fm_match_records WHERE user_a_id = #{userId} AND status = 'pending' ORDER BY created_at DESC LIMIT 1")
    @Results({
        @Result(column = "invite_code", property = "inviteCode"),
        @Result(column = "user_a_id", property = "userAId"),
        @Result(column = "user_b_id", property = "userBId"),
        @Result(column = "user_a_style", property = "userAStyle"),
        @Result(column = "user_b_style", property = "userBStyle"),
        @Result(column = "match_report", property = "matchReport"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "matched_at", property = "matchedAt")
    })
    FmMatchRecord findPendingSentByUserId(@Param("userId") Long userId);
}
