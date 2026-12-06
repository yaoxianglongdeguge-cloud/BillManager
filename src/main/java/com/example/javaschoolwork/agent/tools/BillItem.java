package com.example.javaschoolwork.agent.tools;

import java.math.BigDecimal;

public record BillItem(
        BigDecimal amount,   // 金额，单位元
        String category,     // 餐饮/交通/购物/娱乐/医疗/居住/其他
        String channel,      // 微信/支付宝/银行卡/现金/其他
        String date          // 消费日期 yyyy-MM-dd
) {
}
