package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.DiscountRule;
import com.example.mapper.DiscountRuleMapper;
import com.example.service.DiscountRuleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
public class DiscountRuleServiceImpl extends ServiceImpl<DiscountRuleMapper, DiscountRule> implements DiscountRuleService {

    /**
     * 修改指定等级的折扣规则
     */
    @Override
    public boolean updateDiscountRule(String memberLevel, BigDecimal discountRate, String remark) {
        // 1. 校验参数
        if (!"普通".equals(memberLevel) && !"银卡".equals(memberLevel) && !"VIP".equals(memberLevel)) {
            System.out.println("❌ 会员等级不合法：" + memberLevel);
            return false;
        }
        if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) <= 0 || discountRate.compareTo(new BigDecimal("1.00")) > 0) {
            System.out.println("❌ 折扣率不合法（需0<折扣≤1）：" + discountRate);
            return false;
        }

        // 2. 查询该等级的现有规则
        DiscountRule rule = baseMapper.selectByMemberLevel(memberLevel);
        if (rule == null) {
            System.out.println("❌ 该等级无折扣规则：" + memberLevel);
            return false;
        }

        // 3. 更新规则
        rule.setDiscountRate(discountRate);
        if (StringUtils.hasText(remark)) {
            rule.setRemark(remark);
        }
        return updateById(rule);
    }

    /**
     * 根据会员等级获取折扣率
     */
    @Override
    public BigDecimal getDiscountRateByLevel(String memberLevel) {
        DiscountRule rule = baseMapper.selectByMemberLevel(memberLevel);
        // 无规则则返回1（无优惠）
        return rule == null ? new BigDecimal("1.00") : rule.getDiscountRate();
    }

    /**
     * 计算优惠金额
     * @param originalAmount 消费原价
     * @param memberLevel 会员等级
     * @return 优惠金额（保留2位小数）
     */
    @Override
    public BigDecimal calculateDiscountAmount(BigDecimal originalAmount, String memberLevel) {
        BigDecimal discountRate = getDiscountRateByLevel(memberLevel);
        // 优惠金额 = 原价 * (1 - 折扣率)
        BigDecimal discountAmount = originalAmount.multiply(new BigDecimal("1.00").subtract(discountRate));
        // 保留2位小数（四舍五入）
        return discountAmount.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}