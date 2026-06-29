package com.example.dto;

import lombok.Data;

/**
 * 趋势数据DTO（用于折线图/柱状图）
 */
@Data
public class TrendDataDTO {
    private String date; // 日期（如：2026-03-01）
    private Double rechargeAmount; // 当日充值金额
    private Double consumeAmount; // 当日消费金额
}