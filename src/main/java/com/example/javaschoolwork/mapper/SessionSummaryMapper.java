package com.example.javaschoolwork.mapper;

import com.example.javaschoolwork.entity.SessionSummary;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SessionSummaryMapper {

    @Select("SELECT summary FROM session_summary WHERE user_id = #{uid} and conversation_id = #{cid}")
    String findSummary(@Param("uid") Long userId,@Param("cid") Long conversationId);

    @Select("SELECT * FROM session_summary WHERE user_id = #{uid} and conversation_id = #{cid}")
    SessionSummary find(@Param("uid") Long userId, @Param("cid") Long conversationId);

    @Insert("""
            INSERT INTO session_summary (user_id,conversation_id, summary, covered_until_id)
            VALUES (#{uid},#{cid}, #{summary}, #{coveredUntilId})
            ON DUPLICATE KEY UPDATE
                summary = VALUES(summary),
                covered_until_id = VALUES(covered_until_id)
            """)
    int upsert(
               @Param("uid") Long userId,
               @Param("cid") Long conversationId,
               @Param("summary") String summary,
               @Param("coveredUntilId") Long coveredUntilId);

    @Delete("DELETE FROM session_summary WHERE user_id = #{uid} and conversation_id = #{cid}")
    int deleteByConversationId( @Param("uid") Long userId,
                                @Param("cid") Long conversationId);
}