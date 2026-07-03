package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 小程序用户Mapper (fm_users)
 *
 * @author familymeeting
 */
@Mapper
public interface FmUserMapper {

    @Select("SELECT id, openid, unionid, nickname, avatar_url, share_count, last_share_date, last_share_reward, created_at, updated_at FROM fm_users WHERE openid = #{openid}")
    @Results({
        @Result(column = "avatar_url", property = "avatarUrl"),
        @Result(column = "share_count", property = "shareCount"),
        @Result(column = "last_share_date", property = "lastShareDate"),
        @Result(column = "last_share_reward", property = "lastShareReward"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmUser findByOpenid(@Param("openid") String openid);

    @Select("SELECT id, openid, unionid, nickname, avatar_url, share_count, last_share_date, last_share_reward, created_at, updated_at FROM fm_users WHERE id = #{id}")
    @Results({
        @Result(column = "avatar_url", property = "avatarUrl"),
        @Result(column = "share_count", property = "shareCount"),
        @Result(column = "last_share_date", property = "lastShareDate"),
        @Result(column = "last_share_reward", property = "lastShareReward"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmUser findById(@Param("id") Long id);

    @Insert("INSERT INTO fm_users (openid, unionid, nickname, avatar_url) VALUES (#{openid}, #{unionid}, #{nickname}, #{avatarUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmUser user);

    @Update("UPDATE fm_users SET nickname = #{nickname}, avatar_url = #{avatarUrl} WHERE id = #{id}")
    int update(FmUser user);

    @Update("UPDATE fm_users SET unionid = #{unionid} WHERE openid = #{openid} AND unionid IS NULL")
    int updateUnionid(@Param("openid") String openid, @Param("unionid") String unionid);

    @Select("<script>SELECT id, openid, unionid, nickname, avatar_url, share_count, last_share_date, last_share_reward, created_at, updated_at FROM fm_users ORDER BY ${sortField} ${sortOrder}</script>")
    @Results({
        @Result(column = "avatar_url", property = "avatarUrl"),
        @Result(column = "share_count", property = "shareCount"),
        @Result(column = "last_share_date", property = "lastShareDate"),
        @Result(column = "last_share_reward", property = "lastShareReward"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<FmUser> findAll(
        @Param("sortField") String sortField,
        @Param("sortOrder") String sortOrder
    );

    /**
     * 记录今日分享：share_count +1，更新 last_share_date，快照当前奖励次数
     */
    @Update("UPDATE fm_users SET share_count = share_count + 1, last_share_date = CURDATE(), last_share_reward = #{rewardCount} WHERE id = #{userId}")
    int recordShare(@Param("userId") Long userId, @Param("rewardCount") int rewardCount);

    /**
     * 查询用户今日是否已分享
     */
    @Select("SELECT COALESCE((SELECT last_share_date = CURDATE() FROM fm_users WHERE id = #{userId}), FALSE)")
    Boolean hasSharedToday(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM fm_users")
    long countAll();

    @Update("UPDATE fm_users SET share_count = 0, last_share_date = NULL WHERE id = #{userId}")
    int resetShareCount(@Param("userId") Long userId);
}
