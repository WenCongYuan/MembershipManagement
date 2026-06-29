package com.example.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.ConsumeRecord;
import com.example.entity.MemberInfo;
import com.example.mapper.ConsumeRecordMapper;
import com.example.mapper.MemberInfoMapper;
import com.example.service.ConsumeRecordService;
import com.example.service.DiscountRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class ConsumeRecordServiceImpl extends ServiceImpl<ConsumeRecordMapper, ConsumeRecord> implements ConsumeRecordService {

    @Autowired
    private ConsumeRecordMapper consumeRecordMapper;

    @Autowired
    private DiscountRuleService discountRuleService;

    @Autowired
    private MemberInfoMapper memberInfoMapper;

    /**
     * 消费扣减余额（集成折扣计算，原子事务）
     */
    @Override
    @Transactional
    public boolean consume(Long memberId, BigDecimal amount, String consumeType, String operator) {
        // 1. 参数校验
        System.out.println("📥 消费请求：memberId=" + memberId + ", 原价=" + amount + ", 类型=" + consumeType);
        if (memberId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ 金额/会员ID非法");
            return false;
        }

        // 2. 会员存在性校验
        MemberInfo member = memberInfoMapper.selectById(memberId);
        if (member == null) {
            System.out.println("❌ 会员不存在：" + memberId);
            return false;
        }

        // 3. 核心：计算折扣金额 + 实付金额
        String memberLevel = member.getCurrentLevel();
        BigDecimal discountAmount = discountRuleService.calculateDiscountAmount(amount, memberLevel);
        BigDecimal actualAmount = amount.subtract(discountAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
        System.out.println("💰 折扣计算：原价=" + amount + ", 等级=" + memberLevel + ", 优惠=" + discountAmount + ", 实付=" + actualAmount);

        // 4. 余额校验
        if (member.getBalance().compareTo(actualAmount) < 0) {
            System.out.println("❌ 余额不足：当前" + member.getBalance() + "元，需扣减" + actualAmount + "元");
            return false;
        }

        // 5. 扣减余额（按实付金额扣减）
        int updateCount = memberInfoMapper.reduceBalanceAndAddTotalConsume(memberId, actualAmount);
        if (updateCount == 0) {
            System.out.println("❌ 余额扣减失败");
            return false;
        }

        // 6. 保存消费记录
        ConsumeRecord record = new ConsumeRecord();
        record.setMemberId(memberId);
        record.setConsumeAmount(actualAmount);
        record.setConsumeType(consumeType);
        record.setConsumeTime(new Date());
        record.setOperator(operator);
        record.setOriginalAmount(amount);
        record.setDiscountAmount(discountAmount);
        record.setActualAmount(actualAmount);

        boolean saveResult = save(record);
        System.out.println("📝 消费记录保存：" + saveResult + ", ID=" + record.getId());

        return saveResult;
    }

    @Override
    public List<ConsumeRecord> getConsumeRecordByMemberId(Long memberId) {
        return consumeRecordMapper.selectByMemberId(memberId);
    }
}