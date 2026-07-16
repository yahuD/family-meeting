package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmConversation;
import com.familymeeting.web.model.DailyCount;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 对话会话Mapper (fm_conversations)
 *
 * @author familymeeting
 */
@Mapper
public interface FmConversationMapper {

    @Select("SELECT id, user_id, title, last_message, message_count, is_deleted, child_name, created_at, updated_at FROM fm_conversations WHERE user_id = #{userId} AND is_deleted = 0 ORDER BY updated_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "last_message", property = "lastMessage"),
        @Result(column = "message_count", property = "messageCount"),
        @Result(column = "is_deleted", property = "isDeleted"),
        @Result(column = "child_name", property = "childName"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<FmConversation> findByUserId(@Param("userId") Long userId);

    @Select("SELECT id, user_id, title, last_message, message_count, is_deleted, child_name, created_at, updated_at FROM fm_conversations WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "last_message", property = "lastMessage"),
        @Result(column = "message_count", property = "messageCount"),
        @Result(column = "is_deleted", property = "isDeleted"),
        @Result(column = "child_name", property = "childName"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmConversation findById(@Param("id") Long id);

    @Insert("INSERT INTO fm_conversations (user_id, title, last_message, message_count, child_name) VALUES (#{userId}, #{title}, #{lastMessage}, #{messageCount}, #{childName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmConversation conversation);

    @Update("UPDATE fm_conversations SET title = #{title}, last_message = #{lastMessage}, message_count = #{messageCount} WHERE id = #{id}")
    int update(FmConversation conversation);

    @Update("UPDATE fm_conversations SET is_deleted = 1 WHERE id = #{id}")
    int softDelete(@Param("id") Long id);

    @Update("UPDATE fm_conversations SET title = #{title} WHERE id = #{id}")
    int updateTitle(@Param("id") Long id, @Param("title") String title);

    @Select("SELECT id, user_id, title, last_message, message_count, is_deleted, child_name, created_at, updated_at FROM fm_conversations WHERE is_deleted = 0 ORDER BY updated_at DESC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "last_message", property = "lastMessage"),
        @Result(column = "message_count", property = "messageCount"),
        @Result(column = "is_deleted", property = "isDeleted"),
        @Result(column = "child_name", property = "childName"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<FmConversation> findAll();

    @Select("SELECT COUNT(*) FROM fm_conversations WHERE is_deleted = 0 AND DATE(updated_at) = CURDATE()")
    long countTodayActive();

    @Select("SELECT DATE(created_at) as dt, COUNT(*) as cnt FROM fm_conversations WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) GROUP BY DATE(created_at) ORDER BY dt")
    @Results({
        @Result(column = "dt", property = "date"),
        @Result(column = "cnt", property = "count")
    })
    List<DailyCount> countDailyForLast7Days();

    @Select("SELECT COUNT(DISTINCT user_id) FROM fm_conversations WHERE is_deleted = 0 AND DATE(updated_at) = CURDATE()")
    long countTodayActiveUsers();

    @Select("SELECT COUNT(*) FROM fm_conversations WHERE user_id = #{userId} AND is_deleted = 0")
    int countByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM fm_conversations WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
