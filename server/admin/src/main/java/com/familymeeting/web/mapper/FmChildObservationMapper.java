package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmChildObservation;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 孩子观察记录 Mapper
 */
@Mapper
public interface FmChildObservationMapper {

    @Select("SELECT id, user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url, created_at FROM fm_child_observations WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "child_profile_id", property = "childProfileId"),
        @Result(column = "observed_at", property = "observedAt"),
        @Result(column = "image_url", property = "imageUrl"),
        @Result(column = "thumb_url", property = "thumbUrl"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmChildObservation findById(@Param("id") Long id);

    @Select("SELECT id, user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url, created_at FROM fm_child_observations WHERE user_id = #{userId} ORDER BY observed_at DESC, created_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "child_profile_id", property = "childProfileId"),
        @Result(column = "observed_at", property = "observedAt"),
        @Result(column = "image_url", property = "imageUrl"),
        @Result(column = "thumb_url", property = "thumbUrl"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChildObservation> findByUserId(@Param("userId") Long userId);

    @Select("SELECT id, user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url, created_at FROM fm_child_observations WHERE user_id = #{userId} AND observed_at = #{date} ORDER BY created_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "child_profile_id", property = "childProfileId"),
        @Result(column = "observed_at", property = "observedAt"),
        @Result(column = "image_url", property = "imageUrl"),
        @Result(column = "thumb_url", property = "thumbUrl"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChildObservation> findByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Select("SELECT id, user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url, created_at FROM fm_child_observations WHERE user_id = #{userId} AND observed_at >= #{since} ORDER BY observed_at DESC, created_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "child_profile_id", property = "childProfileId"),
        @Result(column = "observed_at", property = "observedAt"),
        @Result(column = "image_url", property = "imageUrl"),
        @Result(column = "thumb_url", property = "thumbUrl"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChildObservation> findRecentByUserId(@Param("userId") Long userId, @Param("since") LocalDate since);

    @Select("SELECT id, user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url, created_at FROM fm_child_observations WHERE user_id = #{userId} AND observed_at >= #{start} AND observed_at <= #{end} ORDER BY observed_at ASC, created_at ASC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "child_profile_id", property = "childProfileId"),
        @Result(column = "observed_at", property = "observedAt"),
        @Result(column = "image_url", property = "imageUrl"),
        @Result(column = "thumb_url", property = "thumbUrl"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChildObservation> findBetween(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Insert("INSERT INTO fm_child_observations (user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url) VALUES (#{userId}, #{childProfileId}, #{content}, #{mood}, #{observedAt}, #{imageUrl}, #{thumbUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmChildObservation observation);

    @Update("UPDATE fm_child_observations SET content = #{content}, mood = #{mood}, observed_at = #{observedAt}, child_profile_id = #{childProfileId}, image_url = #{imageUrl}, thumb_url = #{thumbUrl} WHERE id = #{id} AND user_id = #{userId}")
    int update(FmChildObservation observation);

    @Delete("DELETE FROM fm_child_observations WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_child_observations WHERE user_id = #{userId} AND observed_at = #{date}")
    int countByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    // ── 管理端 ──

    @Select("<script>" +
        "SELECT id, user_id, child_profile_id, content, mood, observed_at, image_url, thumb_url, created_at " +
        "FROM fm_child_observations" +
        "<where>" +
        "<if test='userId != null'> AND user_id = #{userId}</if>" +
        "<if test='date != null'> AND observed_at = #{date}</if>" +
        "<if test='childProfileId != null'> AND child_profile_id = #{childProfileId}</if>" +
        "</where>" +
        " ORDER BY created_at DESC" +
        "</script>")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "child_profile_id", property = "childProfileId"),
        @Result(column = "observed_at", property = "observedAt"),
        @Result(column = "image_url", property = "imageUrl"),
        @Result(column = "thumb_url", property = "thumbUrl"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmChildObservation> adminList(@Param("userId") Long userId, @Param("date") LocalDate date,
                                       @Param("childProfileId") Long childProfileId);

    @Delete("DELETE FROM fm_child_observations WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM fm_child_observations")
    int countAll();

    @Select("SELECT COUNT(*) FROM fm_child_observations WHERE observed_at = #{today}")
    int countToday(@Param("today") LocalDate today);

    @Select("SELECT COUNT(*) FROM fm_child_observations WHERE YEARWEEK(observed_at, 1) = YEARWEEK(CURDATE(), 1)")
    int countThisWeek();

    @Select("SELECT observed_at AS `date`, COUNT(*) AS `count` FROM fm_child_observations " +
        "WHERE observed_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
        "GROUP BY observed_at ORDER BY observed_at")
    List<com.familymeeting.web.model.DailyCount> countDailyForLast7Days();

    @Select("SELECT mood AS `name`, COUNT(*) AS `count` FROM fm_child_observations " +
        "WHERE mood IS NOT NULL AND mood != '' GROUP BY mood ORDER BY count DESC")
    List<com.familymeeting.web.model.CategoryCount> countByMood();

    @Delete("DELETE FROM fm_child_observations WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
