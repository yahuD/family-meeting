package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmMessageObservationRef;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 消息↔观察引用关系Mapper
 *
 * @author familymeeting
 */
@Mapper
public interface FmMessageObservationRefMapper {

    @Insert("INSERT INTO fm_message_observation_refs (message_id, observation_id) VALUES (#{messageId}, #{observationId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmMessageObservationRef ref);

    @Select("SELECT id, message_id, observation_id, created_at FROM fm_message_observation_refs WHERE message_id = #{messageId}")
    @Results({
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "observation_id", property = "observationId"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmMessageObservationRef> findByMessageId(@Param("messageId") Long messageId);

    @Select("SELECT id, message_id, observation_id, created_at FROM fm_message_observation_refs WHERE observation_id = #{observationId}")
    @Results({
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "observation_id", property = "observationId"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmMessageObservationRef> findByObservationId(@Param("observationId") Long observationId);

    @Select("SELECT id, message_id, observation_id, created_at FROM fm_message_observation_refs WHERE observation_id IN (SELECT o.id FROM fm_child_observations o WHERE o.user_id = #{userId} AND o.observed_at >= #{since})")
    @Results({
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "observation_id", property = "observationId"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmMessageObservationRef> findRecentByUserId(@Param("userId") Long userId, @Param("since") String since);

    @Select("SELECT DISTINCT r.observation_id FROM fm_message_observation_refs r JOIN fm_child_observations o ON r.observation_id = o.id WHERE o.user_id = #{userId}")
    List<Long> findReferencedObservationIds(@Param("userId") Long userId);

    @Delete("<script>DELETE FROM fm_message_observation_refs WHERE message_id IN <foreach collection='messageIds' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>")
    int deleteByMessageIds(@Param("messageIds") List<Long> messageIds);
}
