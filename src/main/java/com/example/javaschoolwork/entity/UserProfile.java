package com.example.javaschoolwork.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_profile")
public class UserProfile {

    private Long userId;

    // channel.default / budget / memo
    private String keyName;

    private String value;

    private LocalDateTime updatedAt;
}