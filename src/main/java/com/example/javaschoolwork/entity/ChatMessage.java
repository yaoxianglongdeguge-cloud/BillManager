package com.example.javaschoolwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chat_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    // 会话 ID（与 user_id 共同构成会话主键）
    private Long conversationId;

    // USER / ASSISTANT
    private String role;

    private String content;

    // 本轮工具调用轨迹（仅 ASSISTANT 有值，JSON 数组）
    private String trace;

    // true = 已压缩进摘要，不再喂给模型；false = 未压缩
    private Boolean summarized;

    private LocalDateTime createTime;
}