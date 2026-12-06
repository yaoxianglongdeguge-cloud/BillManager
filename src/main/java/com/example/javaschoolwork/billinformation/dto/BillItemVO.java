package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BillItemVO {
    private Long id;
    private LocalDate recordTime;
    private BigDecimal amount;
    private String category;
    private String channel;
    private String rawText;
}
