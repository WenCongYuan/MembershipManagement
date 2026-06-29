
package com.example.controller;

import com.example.common.Result;
import com.example.service.MemberLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
        import java.util.Map;

/**
 * 商家端-会员等级管理控制器
 */
@RestController
@RequestMapping("/merchant/level")
@RequiredArgsConstructor
public class MerchantLevelController {

    private final MemberLevelService memberLevelService;

    /**
     * 手动调整会员等级
     */
    @PostMapping("/update")
    public Result updateLevel(
            @RequestParam Long memberId,
            @RequestParam String targetLevel
    ) {
        boolean success = memberLevelService.manualUpdateLevel(memberId, targetLevel);
        if (success) {
            return new Result(200, "等级调整成功", null);
        } else {
            return new Result(400, "等级调整失败（会员不存在或等级不合法）", null);
        }
    }

    /**
     * 查询会员等级及升级进度
     */
    @GetMapping("/info/{memberId}")
    public Result getLevelInfo(@PathVariable Long memberId) {
        Map<String, Object> info = memberLevelService.getMemberLevelInfo(memberId);
        if (400 == (int) info.get("code")) {
            return new Result(400, info.get("msg").toString(), null);
        }
        return new Result(200, "查询等级信息成功", info);
    }

    /**
     * 手动触发等级升级（充值后自动调用，也可手动触发）
     */
    @PostMapping("/upgrade/{memberId}")
    public Result upgradeLevel(@PathVariable Long memberId) {
        boolean success = memberLevelService.autoUpgradeLevel(memberId);
        if (success) {
            return new Result(200, "等级升级完成", null);
        } else {
            return new Result(400, "等级升级失败（会员不存在）", null);
        }
    }
}