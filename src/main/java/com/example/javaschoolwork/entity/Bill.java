package com.example.javaschoolwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@TableName("bill")
public class Bill {

    @TableId(type = IdType.AUTO) // 指定这是主键，且数据库自增
    private Long id;

    private Long userId; // 用户ID

    private BigDecimal amount; // 金额

    private String category; // 分类（餐饮、交通等）

    private LocalDate recordTime; // 消费发生的日期（对应数据库的 DATE）

    private String rawText; // 用户输入的原话（方便前端展示和对账）

    private LocalDateTime createTime; // 数据库自动生成的创建时间

    private String channel;//花费渠道
}
