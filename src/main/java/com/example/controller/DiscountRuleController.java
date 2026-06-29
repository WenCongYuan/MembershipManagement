package com.example.controller;

import com.example.common.Result;
import com.example.service.DiscountRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 商家端-会员折扣规则管理控制器
 */
@RestController
@RequestMapping("/merchant/discount")
@RequiredArgsConstructor
public class DiscountRuleController {

    private final DiscountRuleService discountRuleService;

    /**
     * 修改会员等级折扣规则
     */
    @PostMapping("/update")
    public Result updateDiscountRule(
            @RequestParam String memberLevel,
            @RequestParam BigDecimal discountRate,
            @RequestParam(required = false) String remark
    ) {
        boolean success = discountRuleService.updateDiscountRule(memberLevel, discountRate, remark);
        if (success) {
            return new Result(200, "折扣规则修改成功", null);
        } else {
            return new Result(400, "修改失败（等级不合法/折扣率不合法）", null);
        }
    }

    /**
     * 查询指定等级的折扣率
     */
    @GetMapping("/getRate/{memberLevel}")
    public Result getDiscountRate(@PathVariable String memberLevel) {
        BigDecimal rate = discountRuleService.getDiscountRateByLevel(memberLevel);
        return new Result(200, "查询折扣率成功", rate);
    }
}