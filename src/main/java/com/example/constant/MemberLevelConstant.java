package com.example.constant;

import java.math.BigDecimal;

/**
 * 会员等级规则常量（统一管理升级条件）
 */
public class MemberLevelConstant {
    // 等级名称（和数据库member_level字段值一致）
    public static final String LEVEL_NORMAL = "普通会员";
    public static final String LEVEL_SILVER = "银卡会员";
    public static final String LEVEL_GOLD = "金卡会员";

    // 升级金额阈值（累计充值）
    public static final BigDecimal SILVER_THRESHOLD = new BigDecimal("1000"); // 累计≥1000升银卡
    public static final BigDecimal GOLD_THRESHOLD = new BigDecimal("5000");   // 累计≥5000升金卡

    /**
     * 根据累计充值金额计算会员等级
     */
    public static String calculateLevel(BigDecimal totalRecharge) {
        if (totalRecharge == null) {
            return LEVEL_NORMAL;
        }
        if (totalRecharge.compareTo(GOLD_THRESHOLD) >= 0) {
            return LEVEL_GOLD;
        } else if (totalRecharge.compareTo(SILVER_THRESHOLD) >= 0) {
            return LEVEL_SILVER;
        } else {
            return LEVEL_NORMAL;
        }
    }
}