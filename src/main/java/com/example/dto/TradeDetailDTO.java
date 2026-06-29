package com.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 交易明细DTO：统一充值/消费记录格式
 */
@Data
public class TradeDetailDTO {
    private Long id; // 记录ID
    private Long memberId; // 会员ID
    private String memberName; // 会员姓名
    private String tradeType; // 交易类型（充值/消费）
    private BigDecimal amount; // 交易金额
    private String typeDesc; // 消费类型/充值操作员（扩展字段）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date tradeTime; // 交易时间
    private String operator; // 操作员
    private String memberLevel; // 会员等级
}