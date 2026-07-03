package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmMessageFeedback;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * AI消息反馈Mapper (fm_message_feedback)
 *
 * @author familymeeting
 */
@Mapper
public interface FmMessageFeedbackMapper {

    @Insert("INSERT INTO fm_message_feedback (message_id, user_id, feedback, reason) VALUES (#{messageId}, #{userId}, #{feedback}, #{reason}) ON DUPLICATE KEY UPDATE feedback = VALUES(feedback), reason = VALUES(reason)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int upsert(FmMessageFeedback feedback);

    @Delete("DELETE FROM fm_message_feedback WHERE message_id = #{messageId} AND user_id = #{userId}")
    int delete(@Param("messageId") Long messageId, @Param("userId") Long userId);

    @Select("SELECT id, message_id, user_id, feedback, reason, created_at FROM fm_message_feedback WHERE message_id = #{messageId} AND user_id = #{userId}")
    @Results({
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "user_id", property = "userId"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmMessageFeedback findByMessageAndUser(@Param("messageId") Long messageId, @Param("userId") Long userId);

    @Select("SELECT feedback, COUNT(*) as cnt FROM fm_message_feedback WHERE created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) GROUP BY feedback")
    List<Map<String, Object>> countByFeedback(@Param("days") int days);

    @Select("SELECT reason, COUNT(*) as cnt FROM fm_message_feedback WHERE feedback = 'negative' AND reason IS NOT NULL AND created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) GROUP BY reason")
    List<Map<String, Object>> countNegativeReasons(@Param("days") int days);

    @Select("SELECT COUNT(*) FROM fm_message_feedback WHERE message_id = #{messageId}")
    int countByMessageId(@Param("messageId") Long messageId);

    @Select("<script>SELECT id, message_id, user_id, feedback, reason, created_at FROM fm_message_feedback WHERE message_id IN <foreach collection='messageIds' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>")
    @Results({
        @Result(column = "message_id", property = "messageId"),
        @Result(column = "user_id", property = "userId"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmMessageFeedback> findByMessageIds(@Param("messageIds") List<Long> messageIds);

    @Delete("DELETE FROM fm_message_feedback WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
