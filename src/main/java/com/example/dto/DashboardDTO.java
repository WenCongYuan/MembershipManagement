package com.example.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 运营看板DTO（核心指标）
 */
@Data
public class DashboardDTO {
    private Integer totalMember; // 会员总数（未删除）
    private BigDecimal totalRecharge; // 总充值金额
    private BigDecimal totalConsume; // 总消费金额
    private Integer todayTradeCount; // 今日交易数（充值+消费）
}