package com.example.controller;

import com.example.common.Result;
import com.example.entity.RechargeRecord;
import com.example.mapper.RechargeRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商家端-会员卡充值管理控制器
 */
@RestController
@RequestMapping("/merchant/recharge")
@RequiredArgsConstructor
public class MerchantRechargeController {

    // 1. 日志对象（确保导入org.slf4j.Logger/LoggerFactory）
    private static final Logger log = LoggerFactory.getLogger(MerchantRechargeController.class);
    private final RechargeRecordMapper rechargeRecordMapper;

    // 充值接口
    @PostMapping("/add")
    @Transactional(rollbackFor = Exception.class)
    public Result recharge(@RequestBody RechargeDTO rechargeDTO) {
        try {
            log.info("【会员充值】接收到充值请求，会员ID：{}，充值金额：{}",
                    rechargeDTO.getMemberId(), rechargeDTO.getAmount());

            // 构建充值记录
            RechargeRecord record = new RechargeRecord();
            record.setMemberId(rechargeDTO.getMemberId());
            record.setRechargeAmount(rechargeDTO.getAmount());
            record.setRechargeTime(new Date());
            record.setOperator("管理员"); // 实际应从登录态获取，测试阶段固定

            // 插入充值记录
            rechargeRecordMapper.insert(record);
            log.info("【会员充值】充值成功，充值记录ID：{}", record.getId());

            return new Result(200, "充值成功", null);
        } catch (Exception e) {
            log.error("【会员充值】失败，会员ID：{}，异常信息：", rechargeDTO.getMemberId(), e);
            return new Result(500, "充值失败：" + e.getMessage(), null);
        }
    }

    // 充值记录查询接口
    @GetMapping("/list/{memberId}")
    public Result getRechargeRecord(@PathVariable("memberId") Long memberId) {
        log.info("【充值记录查询】接收到请求，会员ID：{}", memberId);
        // 入参校验
        if (memberId == null || memberId <= 0) {
            log.warn("【充值记录查询】会员ID不合法：{}", memberId);
            return new Result(400, "会员ID必须为正整数", null);
        }
        try {
            // 执行查询（确保Mapper方法存在且SQL正确）
            List<RechargeRecord> rechargeList = rechargeRecordMapper.selectByMemberId(memberId);
            log.info("【充值记录查询】会员ID：{}，查询到记录数：{}", memberId, rechargeList.size());

            // 返回结果（即使空列表也返回200）
            return new Result(200, "查询成功", rechargeList);
        } catch (Exception e) {
            // 修正：2个占位符对应2个参数（memberId + 异常栈）
            log.error("【充值记录查询】会员ID：{} 查询失败，异常信息：", memberId, e);
            return new Result(500, "查询失败：" + e.getMessage(), null);
        }
    }

    // 充值请求DTO（使用lombok的@Data，自动生成getter/setter）
    @Data
    public static class RechargeDTO {
        private Long memberId;
        private BigDecimal amount;
        private String remark; // 备注（数据库无该字段，仅前端传参用）
    }
}