package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.ConsumeRecord;
import java.math.BigDecimal;
import java.util.List;

public interface ConsumeRecordService extends IService<ConsumeRecord> {
    // 消费扣减余额：扣减余额 + 新增消费记录
    boolean consume(Long memberId, BigDecimal amount, String consumeType, String operator);

    // 查询指定会员的消费记录
    List<ConsumeRecord> getConsumeRecordByMemberId(Long memberId);
}