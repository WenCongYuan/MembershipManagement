package com.example.service;

import com.example.entity.MemberInfo;
import java.util.Map;

public interface MemberLevelService {
    // 根据累计充值自动升级等级
    boolean autoUpgradeLevel(Long memberId);

    // 手动调整会员等级
    boolean manualUpdateLevel(Long memberId, String targetLevel);

    // 查询会员等级及进度
    Map<String, Object> getMemberLevelInfo(Long memberId);
}