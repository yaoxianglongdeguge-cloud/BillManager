package com.example.javaschoolwork.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("conversation")
public class Conversation {

    private Long userId;

    private Long conversationId;

    private LocalDateTime createdAt;
}
