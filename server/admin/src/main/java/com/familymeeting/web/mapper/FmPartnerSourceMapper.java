package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmPartnerSource;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 公众号合作号主归因映射 Mapper (fm_partner_sources)
 *
 * @author familymeeting
 */
@Mapper
public interface FmPartnerSourceMapper {

    String SELECT_COLUMNS =
        "id, scene_code, ref_code, partner_name, channel_type, target_apps, status, remark, created_at, updated_at";

    @Insert("INSERT INTO fm_partner_sources (scene_code, ref_code, partner_name, channel_type, target_apps, status, remark) " +
        "VALUES (#{sceneCode}, #{refCode}, #{partnerName}, #{channelType}, #{targetApps}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmPartnerSource source);

    /** 号主列表，status 非空时按状态过滤（管理端筛选用） */
    @Select("<script>SELECT " + SELECT_COLUMNS + " FROM fm_partner_sources " +
        "<if test='status != null'>WHERE status = #{status} </if>" +
        "ORDER BY created_at DESC, id DESC</script>")
    @Results({
        @Result(column = "scene_code", property = "sceneCode"),
        @Result(column = "ref_code", property = "refCode"),
        @Result(column = "partner_name", property = "partnerName"),
        @Result(column = "channel_type", property = "channelType"),
        @Result(column = "target_apps", property = "targetApps"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<FmPartnerSource> findAll(@Param("status") String status);

    @Select("SELECT " + SELECT_COLUMNS + " FROM fm_partner_sources WHERE id = #{id}")
    @Results({
        @Result(column = "scene_code", property = "sceneCode"),
        @Result(column = "ref_code", property = "refCode"),
        @Result(column = "partner_name", property = "partnerName"),
        @Result(column = "channel_type", property = "channelType"),
        @Result(column = "target_apps", property = "targetApps"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmPartnerSource findById(@Param("id") Long id);

    /** 场景/卡片码是否已被号主占用：返回 id，null=不存在 */
    @Select("SELECT id FROM fm_partner_sources WHERE scene_code = #{code} OR ref_code = #{code} LIMIT 1")
    Long existsByCode(@Param("code") String code);

    /** 码是否已被号主占用且目标端覆盖该小程序（both 或精确命中）：返回 id，null=不存在 */
    @Select("SELECT id FROM fm_partner_sources WHERE (scene_code = #{code} OR ref_code = #{code}) " +
        "AND (target_apps = 'both' OR target_apps = #{app}) LIMIT 1")
    Long existsByCodeForApp(@Param("code") String code, @Param("app") String app);

    @Select("SELECT COUNT(*) FROM fm_partner_sources WHERE status = #{status}")
    long countByStatus(@Param("status") String status);

    @Update("UPDATE fm_partner_sources SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE fm_partner_sources SET partner_name = #{partnerName}, remark = #{remark}, target_apps = #{targetApps} WHERE id = #{id}")
    int update(@Param("id") Long id, @Param("partnerName") String partnerName, @Param("remark") String remark,
               @Param("targetApps") String targetApps);

    /** 自动分配用：已占用的全部 scene 码（bd_xxx） */
    @Select("SELECT scene_code FROM fm_partner_sources WHERE scene_code IS NOT NULL AND scene_code <> ''")
    List<String> findAllSceneCodes();

    /** 自动分配用：已占用的全部 ref 码（pub_xxx） */
    @Select("SELECT ref_code FROM fm_partner_sources WHERE ref_code IS NOT NULL AND ref_code <> ''")
    List<String> findAllRefCodes();

    // ── 归因统计（按 source_channel 聚合） ──

    /** 注册数：按 (source_channel, app_source) 分组计数；app_source 为空的老行按家晤（原始默认端）兜底 */
    @Select("SELECT source_channel AS code, COALESCE(app_source, 'family_meeting') AS app, COUNT(*) AS cnt FROM fm_users " +
        "WHERE source_channel IS NOT NULL AND source_channel <> '' " +
        "GROUP BY source_channel, COALESCE(app_source, 'family_meeting')")
    List<Map<String, Object>> countRegisterBySourceChannel();

    /** 测评完成数：fm_assessment_results JOIN fm_users 按 (source_channel, app_source) 分组（去重用户） */
    @Select("SELECT u.source_channel AS code, COALESCE(u.app_source, 'family_meeting') AS app, COUNT(DISTINCT a.user_id) AS cnt " +
        "FROM fm_assessment_results a JOIN fm_users u ON a.user_id = u.id " +
        "WHERE u.source_channel IS NOT NULL AND u.source_channel <> '' " +
        "AND a.assessment_type = 'parenting_style' " +
        "GROUP BY u.source_channel, COALESCE(u.app_source, 'family_meeting')")
    List<Map<String, Object>> countAssessedBySourceChannel();
}
