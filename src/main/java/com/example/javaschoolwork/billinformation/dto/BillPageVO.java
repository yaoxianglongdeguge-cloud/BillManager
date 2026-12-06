package com.example.javaschoolwork.billinformation.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class BillPageVO {
    private List<BillItemVO> list;
    private BigDecimal totalAmount;
    private Integer count;
    private Integer page;
    private Integer size;
}
