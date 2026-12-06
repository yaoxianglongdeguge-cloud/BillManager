package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyStatVO {
    private LocalDate date;
    private BigDecimal total;
    private Integer count;
}
