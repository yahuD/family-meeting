package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmChallengeCheckin;
import com.familymeeting.web.model.DailyCount;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 挑战打卡记录Mapper (fm_challenge_checkins)
 *
 * @author familymeeting
 */
@Mapper
public interface FmChallengeCheckinMapper {

    @Select("SELECT id, user_challenge_id, user_id, checkin_date, completed, note, note_type, voice_url, ai_encouragement, created_at FROM fm_challenge_checkins WHERE user_challenge_id = #{userChallengeId} ORDER BY checkin_date ASC")
    @Results({
        @Result(column = "user_challenge_id", property = "userChallengeId"),
        @Result(column = "user_id", property = "userId"),
        @Result(column = "checkin_date", property = "checkinDate"),
        @Result(column = "note_type", property = "noteType"),
        @Result(column = "voice_url", property = "voiceUrl"),
        @Result(column = "ai_encouragement", property = "aiEncouragement"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChallengeCheckin> findByUserChallengeId(@Param("userChallengeId") Long userChallengeId);

    @Select("SELECT id, user_challenge_id, user_id, checkin_date, completed, note, note_type, voice_url, ai_encouragement, created_at FROM fm_challenge_checkins WHERE user_challenge_id = #{userChallengeId} AND checkin_date = #{checkinDate}")
    @Results({
        @Result(column = "user_challenge_id", property = "userChallengeId"),
        @Result(column = "user_id", property = "userId"),
        @Result(column = "checkin_date", property = "checkinDate"),
        @Result(column = "note_type", property = "noteType"),
        @Result(column = "voice_url", property = "voiceUrl"),
        @Result(column = "ai_encouragement", property = "aiEncouragement"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmChallengeCheckin findByChallengeAndDate(@Param("userChallengeId") Long userChallengeId, @Param("checkinDate") LocalDate checkinDate);

    @Insert("INSERT INTO fm_challenge_checkins (user_challenge_id, user_id, checkin_date, completed, note, note_type, voice_url, ai_encouragement) VALUES (#{userChallengeId}, #{userId}, #{checkinDate}, #{completed}, #{note}, #{noteType}, #{voiceUrl}, #{aiEncouragement})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmChallengeCheckin checkin);

    @Select("SELECT checkin_date as dt, COUNT(*) as cnt FROM fm_challenge_checkins WHERE checkin_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) AND checkin_date <= CURDATE() AND completed = 1 GROUP BY checkin_date ORDER BY dt")
    @Results({
        @Result(column = "dt", property = "date"),
        @Result(column = "cnt", property = "count")
    })
    List<DailyCount> countDailyForLast7Days();

    @Delete("DELETE FROM fm_challenge_checkins WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
