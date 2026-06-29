package com.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dto.MemberPageQueryDTO;
import com.example.entity.MemberInfo;
import com.example.entity.SysUser;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员信息业务逻辑接口
 */
public interface MemberInfoService extends IService<MemberInfo> {
    // 新增会员（封装业务逻辑：先检查用户是否存在，再新增会员）
    boolean addMember(MemberInfo memberInfo, SysUser sysUser);

    // 查询所有会员列表
    List<MemberInfo> getAllMembers();

    // 修改会员信息
    boolean updateMemberInfo(MemberInfo memberInfo);

    // 逻辑删除会员
    boolean deleteMember(Long memberId);

    // 分页查询会员（支持多条件搜索）
    IPage<MemberInfo> pageQuery(MemberPageQueryDTO queryDTO);

     //根据用户ID查询会员信息
    MemberInfo getByUserId(Long userId);

     //判断用户是否有有效会员卡（非普通会员=已开通）
    boolean hasValidMemberCard(Long userId);

    // 扣减会员余额（商品购买专用）
    boolean updateBalance(Long memberId, BigDecimal amount);
}