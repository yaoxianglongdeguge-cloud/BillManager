package com.example.javaschoolwork.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("session_summary")
public class SessionSummary {

    private Long conversationId;

    // 压缩后的摘要正文
    private String summary;

    // 摘要已覆盖到 chat_message.id 的上界
    private Long coveredUntilId;

    private LocalDateTime updatedAt;
}