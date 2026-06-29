package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.DiscountRule;
import java.math.BigDecimal;

public interface DiscountRuleService extends IService<DiscountRule> {
    // 修改指定等级的折扣规则
    boolean updateDiscountRule(String memberLevel, BigDecimal discountRate, String remark);

    // 根据会员等级获取折扣率
    BigDecimal getDiscountRateByLevel(String memberLevel);

    // 计算优惠金额（原价 * (1 - 折扣率)）
    BigDecimal calculateDiscountAmount(BigDecimal originalAmount, String memberLevel);
}