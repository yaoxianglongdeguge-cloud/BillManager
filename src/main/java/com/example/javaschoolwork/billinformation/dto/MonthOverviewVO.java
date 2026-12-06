package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MonthOverviewVO {
    private String month;
    private BigDecimal totalAmount;
    private Integer count;
    private BigDecimal dailyAvg;
    private BigDecimal predictedMonthEnd;
    private BigDecimal lastMonthTotal;
    private Double changePercent;
}
