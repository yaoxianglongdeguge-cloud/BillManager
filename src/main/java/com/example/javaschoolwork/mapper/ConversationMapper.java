package com.example.javaschoolwork.mapper;

import com.example.javaschoolwork.entity.Conversation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ConversationMapper {

    @Insert("INSERT INTO conversation (user_id, conversation_id) VALUES (#{userId}, #{conversationId})")
    int insert(@Param("userId") Long userId, @Param("conversationId") Long conversationId);

    @Select("SELECT MAX(conversation_id) FROM conversation WHERE user_id = #{userId}")
    Long selectMaxConversationId(@Param("userId") Long userId);

    @Select("""
            SELECT conversation_id FROM conversation
            WHERE user_id = #{userId}
            ORDER BY conversation_id ASC
            """)
    List<Long> selectConversationIds(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM conversation WHERE user_id = #{userId} AND conversation_id = #{conversationId}")
    int countById(@Param("userId") Long userId, @Param("conversationId") Long conversationId);

    @Select("""
            SELECT * FROM conversation
            WHERE user_id = #{userId}
            ORDER BY conversation_id ASC
            """)
    List<Conversation> selectByUserId(@Param("userId") Long userId);
}
