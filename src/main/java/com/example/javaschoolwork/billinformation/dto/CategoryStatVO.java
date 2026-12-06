package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CategoryStatVO {
    private String category;
    private BigDecimal total;
    private Integer count;
    private BigDecimal max;
    private Double percent;
}
