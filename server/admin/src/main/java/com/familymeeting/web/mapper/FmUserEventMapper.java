package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmUserEvent;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 埋点事件 Mapper
 *
 * @author familymeeting
 */
@Mapper
public interface FmUserEventMapper {

    @Insert("<script>" +
        "INSERT INTO fm_user_events (user_id, event, props, app_source) VALUES " +
        "<foreach collection='list' item='e' separator=','>" +
        "(#{e.userId}, #{e.event}, #{e.props}, #{e.appSource})" +
        "</foreach>" +
        "</script>")
    int batchInsert(@Param("list") List<FmUserEvent> events);

    @Delete("DELETE FROM fm_user_events WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
