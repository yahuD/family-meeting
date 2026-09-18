package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmMicroAction;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 今晚行动 Mapper
 *
 * @author familymeeting
 */
@Mapper
public interface FmMicroActionMapper {

    @Insert("INSERT INTO fm_micro_actions (user_id, scenario_record_id, scenario_id, scenario_category, " +
        "action_text, action_source, status) " +
        "VALUES (#{userId}, #{scenarioRecordId}, #{scenarioId}, #{scenarioCategory}, " +
        "#{actionText}, #{actionSource}, 'pending')")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmMicroAction action);

    /**
     * 查询用户某时间窗内的行动（JOIN 取场景标题）。
     * missed / 轨迹分桶由 Service 层按 created_at 派生，SQL 不做 CASE。
     */
    @Select("SELECT a.id, a.user_id, a.scenario_record_id, a.scenario_id, a.scenario_category, " +
        "a.action_text, a.status, a.reaction, a.note, a.created_at, a.checked_at, " +
        "r.scenario_title " +
        "FROM fm_micro_actions a LEFT JOIN fm_scenario_records r ON a.scenario_record_id = r.id " +
        "WHERE a.user_id = #{userId} AND a.created_at >= #{since} " +
        "ORDER BY a.created_at DESC")
    List<Map<String, Object>> findSinceWithScenarioTitle(@Param("userId") Long userId,
                                                          @Param("since") String since);

    /**
     * 打卡更新：仅 pending 行可流转（幂等由 status 条件 + 40901 业务码兜底）。
     */
    @Update("UPDATE fm_micro_actions SET status = #{status}, reaction = #{reaction}, " +
        "note = #{note}, checked_at = NOW() " +
        "WHERE id = #{id} AND user_id = #{userId} AND status = 'pending'")
    int checkin(@Param("id") Long id, @Param("userId") Long userId,
                @Param("status") String status, @Param("reaction") String reaction,
                @Param("note") String note);

    @Select("SELECT id, status FROM fm_micro_actions WHERE id = #{id} AND user_id = #{userId}")
    Map<String, Object> findOwnStatus(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM fm_micro_actions WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
