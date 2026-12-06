package com.example.javaschoolwork.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;             // 用户的唯一标识

    private String username;     // 登录账号（唯一，不能重复）

    private String password;     // 加密后的密码

    private String nickname;     // 用户昵称

    private LocalDateTime createTime;

}
