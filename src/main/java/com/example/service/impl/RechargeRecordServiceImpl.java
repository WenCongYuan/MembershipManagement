package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.MemberInfo;
import com.example.entity.RechargeRecord;
import com.example.mapper.MemberInfoMapper;
import com.example.mapper.RechargeRecordMapper;
import com.example.service.RechargeRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 新增事务注解

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RechargeRecordServiceImpl extends ServiceImpl<RechargeRecordMapper, RechargeRecord> implements RechargeRecordService {

    private final MemberInfoMapper memberInfoMapper;

    @Override
    public List<RechargeRecord> getRechargeRecordByMemberId(Long memberId) {
        LambdaQueryWrapper<RechargeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargeRecord::getMemberId, memberId);
        wrapper.orderByDesc(RechargeRecord::getRechargeTime); // 按充值时间倒序
        return baseMapper.selectList(wrapper);
    }

    // 核心：添加@Transactional，确保两步操作要么都成功，要么都回滚
    @Transactional(rollbackFor = Exception.class)
    public boolean recharge(Long memberId, BigDecimal amount, String operator) {
        try {
            // 1. 先查询会员是否存在
            MemberInfo member = memberInfoMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在"); // 抛运行时异常，触发回滚

            }

            // 2. 更新会员余额（累加）
            BigDecimal newBalance = member.getBalance().add(amount);
            member.setBalance(newBalance);
            int updateCount = memberInfoMapper.updateById(member);
            if (updateCount == 0) {
                throw new RuntimeException("余额更新失败"); // 抛异常回滚

            }

            // 3. 保存充值记录（确保字段和数据库一致）
            RechargeRecord record = new RechargeRecord();
            record.setMemberId(memberId);
            record.setRechargeAmount(amount);
            record.setRechargeTime(new Date());
            record.setOperator(operator);
//            record.setRemark("无"); // 补充备注字段，避免数据库非空约束报错

            boolean saveResult = save(record);
            if (!saveResult) {
                System.out.println("充值记录保存失败！");
                throw new RuntimeException("充值记录保存失败"); // 主动抛异常触发回滚
            }

            // 验证更新后的余额
            MemberInfo updatedMember = memberInfoMapper.selectById(memberId);
            System.out.println("更新后会员余额：" + updatedMember.getBalance());

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            // 异常时事务自动回滚，余额不会更新
            return false;
        }
    }
}