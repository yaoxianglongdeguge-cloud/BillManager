package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChannelStatVO {
    private String channel;
    private BigDecimal total;
    private Integer count;
    private Double percent;
}
