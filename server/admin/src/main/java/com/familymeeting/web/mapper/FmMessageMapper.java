package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 消息Mapper (fm_messages)
 *
 * @author familymeeting
 */
@Mapper
public interface FmMessageMapper {

    @Select("SELECT id, conversation_id, role, content, content_type, voice_url, voice_duration, tokens_used, created_at FROM fm_messages WHERE conversation_id = #{conversationId} ORDER BY created_at ASC")
    @Results({
        @Result(column = "conversation_id", property = "conversationId"),
        @Result(column = "content_type", property = "contentType"),
        @Result(column = "voice_url", property = "voiceUrl"),
        @Result(column = "voice_duration", property = "voiceDuration"),
        @Result(column = "tokens_used", property = "tokensUsed"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmMessage> findByConversationId(@Param("conversationId") Long conversationId);

    @Select("SELECT id, conversation_id, role, content, content_type, voice_url, voice_duration, tokens_used, created_at FROM fm_messages WHERE conversation_id = #{conversationId} ORDER BY created_at DESC LIMIT #{limit}")
    @Results({
        @Result(column = "conversation_id", property = "conversationId"),
        @Result(column = "content_type", property = "contentType"),
        @Result(column = "voice_url", property = "voiceUrl"),
        @Result(column = "voice_duration", property = "voiceDuration"),
        @Result(column = "tokens_used", property = "tokensUsed"),
        @Result(column = "created_at", property = "createdAt")
    })
    List<FmMessage> findRecentByConversationId(@Param("conversationId") Long conversationId, @Param("limit") int limit);

    @Insert("INSERT INTO fm_messages (conversation_id, role, content, content_type, voice_url, voice_duration, tokens_used) VALUES (#{conversationId}, #{role}, #{content}, #{contentType}, #{voiceUrl}, #{voiceDuration}, #{tokensUsed})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmMessage message);

    @Select("SELECT id, conversation_id, role, content, content_type, voice_url, voice_duration, tokens_used, created_at FROM fm_messages WHERE id = #{id}")
    @Results({
        @Result(column = "conversation_id", property = "conversationId"),
        @Result(column = "content_type", property = "contentType"),
        @Result(column = "voice_url", property = "voiceUrl"),
        @Result(column = "voice_duration", property = "voiceDuration"),
        @Result(column = "tokens_used", property = "tokensUsed"),
        @Result(column = "created_at", property = "createdAt")
    })
    FmMessage findById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM fm_messages WHERE role = 'user' AND DATE(created_at) = CURDATE() AND conversation_id IN (SELECT id FROM fm_conversations WHERE user_id = #{userId})")
    int countTodayUserMessages(@Param("userId") Long userId);
}
