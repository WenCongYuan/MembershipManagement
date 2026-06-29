package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.RechargeRecord;

import java.math.BigDecimal;
import java.util.List;

public interface RechargeRecordService extends IService<RechargeRecord> {
    // 充值操作：新增充值记录 + 更新会员余额
    boolean recharge(Long memberId, BigDecimal amount, String operator);

    // 查询指定会员的充值记录
    List<RechargeRecord> getRechargeRecordByMemberId(Long memberId);
}