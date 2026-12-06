package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class MonthStatsVO {
    private String month;
    private BigDecimal totalAmount;
    private Integer count;
    private List<CategoryStatVO> categories;
}
