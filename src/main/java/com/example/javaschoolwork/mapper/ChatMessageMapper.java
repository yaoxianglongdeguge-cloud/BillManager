package com.example.javaschoolwork.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.javaschoolwork.entity.ChatMessage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 会话主键是 (user_id, conversation_id)，所以所有查询都必须带 user_id。
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    /** 给模型看：未压缩的最近 n 条，按时间正序返回 */
    @Select("""
            SELECT * FROM (
                SELECT * FROM chat_message
                WHERE user_id = #{uid} AND conversation_id = #{cid} AND summarized = 0
                ORDER BY id DESC
                LIMIT #{limit}
            ) t ORDER BY t.id ASC
            """)
    List<ChatMessage> selectRecentUnsummarized(@Param("uid") Long userId,
                                               @Param("cid") Long conversationId,
                                               @Param("limit") int limit);

    /** 待压缩：未压缩的最老 n 条 */
    @Select("""
            SELECT * FROM chat_message
            WHERE user_id = #{uid} AND conversation_id = #{cid} AND summarized = 0
            ORDER BY id ASC
            LIMIT #{limit}
            """)
    List<ChatMessage> selectOldestUnsummarized(@Param("uid") Long userId,
                                               @Param("cid") Long conversationId,
                                               @Param("limit") int limit);

    /** 未压缩条数（判断是否该触发压缩） */
    @Select("""
            SELECT COUNT(*) FROM chat_message
            WHERE user_id = #{uid} AND conversation_id = #{cid} AND summarized = 0
            """)
    int countUnsummarized(@Param("uid") Long userId,
                          @Param("cid") Long conversationId);

    /** 标记为已压缩（不物理删除，用户仍能看到） */
    @Update("""
            UPDATE chat_message SET summarized = 1
            WHERE user_id = #{uid} AND conversation_id = #{cid} AND id <= #{maxId}
            """)
    int markSummarized(@Param("uid") Long userId,
                       @Param("cid") Long conversationId,
                       @Param("maxId") Long maxId);

    /** 全量历史（给用户看，不受压缩影响） */
    @Select("""
            SELECT * FROM chat_message
            WHERE user_id = #{uid} AND conversation_id = #{cid}
            ORDER BY id ASC
            """)
    List<ChatMessage> selectAllByConversation(@Param("uid") Long userId,
                                              @Param("cid") Long conversationId);

    /** 清空某个会话 */
    @Delete("DELETE FROM chat_message WHERE user_id = #{uid} AND conversation_id = #{cid}")
    int deleteByConversationId(@Param("uid") Long userId,
                               @Param("cid") Long conversationId);

    /** 按用户统计 */
    @Select("SELECT COUNT(*) FROM chat_message WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT DISTINCT conversation_id FROM chat_message
            WHERE user_id = #{userId}
            ORDER BY conversation_id ASC
            """)
    List<Long> selectConversationIds(@Param("userId") Long userId);

    @Select("SELECT MAX(conversation_id) FROM chat_message WHERE user_id = #{userId}")
    Long selectMaxConversationId(@Param("userId") Long userId);
}
