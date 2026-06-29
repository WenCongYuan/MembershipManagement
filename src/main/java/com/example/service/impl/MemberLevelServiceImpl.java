package com.example.service.impl;

import com.example.constant.MemberLevelConstant;
import com.example.entity.MemberInfo;
import com.example.mapper.MemberInfoMapper;
import com.example.service.MemberLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class MemberLevelServiceImpl implements MemberLevelService {

    @Autowired
    private MemberInfoMapper memberInfoMapper;

    // 对齐MemberLevelConstant的规则：普通(＜1000)、银卡(1000-4999)、金卡(≥5000)
    @Override
    public boolean autoUpgradeLevel(Long memberId) {
        if (memberId == null) return false;

        // 1. 查询会员当前累计充值和等级
        MemberInfo member = memberInfoMapper.selectById(memberId);
        if (member == null) return false;

        BigDecimal totalRecharge = member.getTotalRecharge();
        // 统一用常量类计算等级
        String newLevel = MemberLevelConstant.calculateLevel(totalRecharge);
        String currentLevel = member.getMemberLevel() != null ? member.getMemberLevel() : MemberLevelConstant.LEVEL_NORMAL;

        // 2. 等级变化则更新
        if (!newLevel.equals(currentLevel)) {
            System.out.println("🏆 会员" + memberId + "等级升级：" + currentLevel + "→" + newLevel);
            member.setMemberLevel(newLevel);
            member.setCurrentLevel(newLevel);
            return memberInfoMapper.updateById(member) > 0;
        }
        return true;
    }

    // 手动调整等级：对齐常量类的命名
    @Override
    public boolean manualUpdateLevel(Long memberId, String targetLevel) {
        // 校验等级合法性（仅允许常量类的三个等级）
        if (!targetLevel.equals(MemberLevelConstant.LEVEL_NORMAL) &&
                !targetLevel.equals(MemberLevelConstant.LEVEL_SILVER) &&
                !targetLevel.equals(MemberLevelConstant.LEVEL_GOLD)) {
            System.out.println("❌ 等级不合法：" + targetLevel);
            return false;
        }
        // 同时更新memberLevel和currentLevel
        MemberInfo member = new MemberInfo();
        member.setId(memberId);
        member.setMemberLevel(targetLevel);
        member.setCurrentLevel(targetLevel);
        return memberInfoMapper.updateById(member) > 0;
    }

    // 查询等级及升级进度：对齐常量类规则
    @Override
    public Map<String, Object> getMemberLevelInfo(Long memberId) {
        Map<String, Object> result = new HashMap<>();
        MemberInfo member = memberInfoMapper.selectById(memberId);
        if (member == null) {
            result.put("code", 400);
            result.put("msg", "会员不存在");
            return result;
        }

        BigDecimal totalRecharge = member.getTotalRecharge();
        String currentLevel = member.getMemberLevel() != null ? member.getMemberLevel() : MemberLevelConstant.LEVEL_NORMAL;
        BigDecimal nextLevelNeed = BigDecimal.ZERO;

        // 计算升级到下一级还需充值多少（对齐常量类阈值）
        if (MemberLevelConstant.LEVEL_NORMAL.equals(currentLevel)) {
            nextLevelNeed = MemberLevelConstant.SILVER_THRESHOLD.subtract(totalRecharge);
        } else if (MemberLevelConstant.LEVEL_SILVER.equals(currentLevel)) {
            nextLevelNeed = MemberLevelConstant.GOLD_THRESHOLD.subtract(totalRecharge);
        } else {
            nextLevelNeed = BigDecimal.ZERO; // 金卡已满级
        }

        result.put("code", 200);
        result.put("memberId", memberId);
        result.put("currentLevel", currentLevel);
        result.put("totalRecharge", totalRecharge);
        result.put("nextLevelNeed", nextLevelNeed.max(BigDecimal.ZERO)); // 避免负数
        return result;
    }
}