package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmUser;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 小程序用户Mapper (fm_users)
 *
 * @author familymeeting
 */
@Mapper
public interface FmUserMapper {

    String SELECT_COLUMNS =
        "id, openid, unionid, app_source, source_channel, nickname, avatar_url, share_count, last_share_date, last_share_reward, seed_status, seed_joined_at, seed_application_note, last_login_at, wx_review_flag, created_at, updated_at";

    String RESULT_MAPPINGS = "{"
        + "@Result(column = \"avatar_url\", property = \"avatarUrl\"),"
        + "@Result(column = \"app_source\", property = \"appSource\"),"
        + "@Result(column = \"source_channel\", property = \"sourceChannel\"),"
        + "@Result(column = \"share_count\", property = \"shareCount\"),"
        + "@Result(column = \"last_share_date\", property = \"lastShareDate\"),"
        + "@Result(column = \"last_share_reward\", property = \"lastShareReward\"),"
        + "@Result(column = \"seed_status\", property = \"seedStatus\"),"
        + "@Result(column = \"seed_joined_at\", property = \"seedJoinedAt\"),"
        + "@Result(column = \"seed_application_note\", property = \"seedApplicationNote\"),"
        + "@Result(column = \"last_login_at\", property = \"lastLoginAt\"),"
        + "@Result(column = \"wx_review_flag\", property = \"wxReviewFlag\"),"
        + "@Result(column = \"created_at\", property = \"createdAt\"),"
        + "@Result(column = \"updated_at\", property = \"updatedAt\")}";

    @Select("SELECT " + SELECT_COLUMNS + " FROM fm_users WHERE openid = #{openid}")
    @Results(id = "fmUserResult", value = {
        @Result(column = "avatar_url", property = "avatarUrl"),
        @Result(column = "app_source", property = "appSource"),
        @Result(column = "source_channel", property = "sourceChannel"),
        @Result(column = "share_count", property = "shareCount"),
        @Result(column = "last_share_date", property = "lastShareDate"),
        @Result(column = "last_share_reward", property = "lastShareReward"),
        @Result(column = "seed_status", property = "seedStatus"),
        @Result(column = "seed_joined_at", property = "seedJoinedAt"),
        @Result(column = "seed_application_note", property = "seedApplicationNote"),
        @Result(column = "last_login_at", property = "lastLoginAt"),
        @Result(column = "wx_review_flag", property = "wxReviewFlag"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmUser findByOpenid(@Param("openid") String openid);

    @Select("SELECT " + SELECT_COLUMNS + " FROM fm_users WHERE unionid = #{unionid}")
    @ResultMap("fmUserResult")
    FmUser findByUnionid(@Param("unionid") String unionid);

    /**
     * 合并查询：一次匹配 openid 或 unionid（优先 openid 精确匹配）
     */
    @Select("SELECT " + SELECT_COLUMNS
        + " FROM fm_users WHERE openid = #{openid}"
        + " OR (unionid IS NOT NULL AND unionid = #{unionid})"
        + " ORDER BY CASE WHEN openid = #{openid} THEN 0 ELSE 1 END LIMIT 1")
    @ResultMap("fmUserResult")
    FmUser findByOpenidOrUnionid(
        @Param("openid") String openid,
        @Param("unionid") String unionid
    );

    @Select("SELECT " + SELECT_COLUMNS + " FROM fm_users WHERE id = #{id}")
    @ResultMap("fmUserResult")
    FmUser findById(@Param("id") Long id);

    @Insert("INSERT INTO fm_users (openid, unionid, app_source, source_channel, nickname, avatar_url) VALUES (#{openid}, #{unionid}, #{appSource}, #{sourceChannel}, #{nickname}, #{avatarUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmUser user);

    /**
     * 老用户首次归因补写：仅当 source_channel 为 NULL 时写入，COALESCE 保证不覆盖非空来源
     */
    @Update("UPDATE fm_users SET source_channel = COALESCE(source_channel, #{sourceChannel}) WHERE openid = #{openid}")
    int updateSourceChannelIfNull(@Param("openid") String openid, @Param("sourceChannel") String sourceChannel);

    @Update("UPDATE fm_users SET nickname = #{nickname}, avatar_url = #{avatarUrl} WHERE id = #{id}")
    int update(FmUser user);

    @Update("UPDATE fm_users SET unionid = #{unionid} WHERE openid = #{openid} AND (unionid IS NULL OR unionid = '')")
    int updateUnionid(@Param("openid") String openid, @Param("unionid") String unionid);

    /**
     * 合并写入：unionid 补全 + last_login_at 更新，减少一次 DB 往返
     */
    @Update("UPDATE fm_users SET unionid = #{unionid}, last_login_at = NOW()"
        + " WHERE openid = #{openid} AND (unionid IS NULL OR unionid = '')")
    int updateUnionidAndLastLogin(
        @Param("openid") String openid,
        @Param("unionid") String unionid
    );

    @Select("<script>SELECT " + SELECT_COLUMNS + " FROM fm_users"
        + "<where>"
        + "<if test='appSource != null and appSource != \"\"'>app_source = #{appSource}</if>"
        + "<if test='wxReviewFlag != null'> AND wx_review_flag = #{wxReviewFlag}</if>"
        + "<if test='unionid != null and unionid != \"\"'> AND unionid LIKE CONCAT('%', #{unionid}, '%')</if>"
        + "</where>"
        + " ORDER BY ${sortField} ${sortOrder}</script>")
    @ResultMap("fmUserResult")
    List<FmUser> findAll(
        @Param("sortField") String sortField,
        @Param("sortOrder") String sortOrder,
        @Param("appSource") String appSource,
        @Param("wxReviewFlag") Integer wxReviewFlag,
        @Param("unionid") String unionid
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

    /**
     * 提交种子用户申请：写入申请理由和初始状态
     */
    @Update("UPDATE fm_users SET seed_status = 'applied', seed_application_note = #{note} WHERE id = #{userId} AND seed_status IS NULL")
    int applySeed(@Param("userId") Long userId, @Param("note") String note);

    /**
     * 审核种子用户：通过时写入加入时间，拒绝时清空
     */
    @Update("UPDATE fm_users SET seed_status = #{seedStatus}, seed_joined_at = #{seedJoinedAt} WHERE id = #{userId}")
    int updateSeedStatus(@Param("userId") Long userId, @Param("seedStatus") String seedStatus, @Param("seedJoinedAt") LocalDateTime seedJoinedAt);

    /**
     * 按状态查询种子用户申请列表
     */
    @Select("<script>SELECT " + SELECT_COLUMNS + " FROM fm_users WHERE seed_status IS NOT NULL"
        + "<if test='seedStatus != null and seedStatus != \"\"'> AND seed_status = #{seedStatus}</if>"
        + " ORDER BY updated_at DESC</script>")
    @ResultMap("fmUserResult")
    List<FmUser> findSeedApplicants(@Param("seedStatus") String seedStatus);

    /**
     * 按状态统计种子用户数量
     */
    @Select("<script>SELECT COUNT(*) FROM fm_users WHERE seed_status IS NOT NULL"
        + "<if test='seedStatus != null and seedStatus != \"\"'> AND seed_status = #{seedStatus}</if></script>")
    long countBySeedStatus(@Param("seedStatus") String seedStatus);

    /**
     * 更新最近登录时间
     */
    @Update("UPDATE fm_users SET last_login_at = NOW() WHERE id = #{userId}")
    int updateLastLogin(@Param("userId") Long userId);

    /**
     * 标记/取消标记疑似微信审核用户
     */
    @Update("UPDATE fm_users SET wx_review_flag = #{flag} WHERE id = #{userId}")
    int updateWxReviewFlag(@Param("userId") Long userId, @Param("flag") Integer flag);
}
