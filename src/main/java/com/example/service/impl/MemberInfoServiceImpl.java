package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dto.MemberPageQueryDTO;
import com.example.entity.MemberInfo;
import com.example.entity.SysUser;
import com.example.mapper.MemberInfoMapper;
import com.example.mapper.SysUserMapper;
import com.example.constant.MemberLevelConstant;
import com.example.service.MemberInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 会员信息业务逻辑实现类
 */
@Service
public class MemberInfoServiceImpl extends ServiceImpl<MemberInfoMapper, MemberInfo> implements MemberInfoService {

    // 注入SysUserMapper，用于检查用户是否存在
    @Autowired
    private SysUserMapper sysUserMapper;


    /**
     * 新增会员（先创建sys_user，再关联user_id到member_info）
     */
    @Override
    @Transactional // 事务保证：创建用户+新增会员要么都成功，要么都失败
    public boolean addMember(MemberInfo memberInfo, SysUser sysUser) {
        // 1. 校验必填参数（姓名、手机号）
        if (!StringUtils.hasText(memberInfo.getName()) || !StringUtils.hasText(sysUser.getPhone())) {
            System.out.println("姓名/手机号为空，返回false");
            return false;
        }

        // 2. 初始化sys_user数据
        sysUser.setUsername(sysUser.getPhone()); // 用户名默认用手机号
        sysUser.setPassword("123456"); // 默认密码（可后续修改）
        sysUser.setCreateTime(new Date());
        sysUser.setRole(2);

        // 3. 插入sys_user，获取自增的id
        sysUserMapper.insert(sysUser);
        Long userId = sysUser.getId();

        // 4. 关联user_id到member_info
        memberInfo.setUserId(userId);
        // 补充默认值
        if (memberInfo.getBalance() == null) {
            memberInfo.setBalance(BigDecimal.ZERO);
        }
        if (!StringUtils.hasText(memberInfo.getMemberLevel())) {
            memberInfo.setMemberLevel(MemberLevelConstant.LEVEL_NORMAL); // 普通会员
        }
        if (!StringUtils.hasText(memberInfo.getCurrentLevel())) {
            memberInfo.setCurrentLevel(MemberLevelConstant.LEVEL_NORMAL); // 同步
        }

        // 5. 插入member_info
        return this.save(memberInfo);
    }

    /**
     * 查询所有会员列表
     */
    @Override
    public List<MemberInfo> getAllMembers() {
        return this.list(); // 仅查询未删除的会员（@TableLogic自动过滤deleted=1）
    }

    /**
     * 修改会员信息
     */
    @Override
    public boolean updateMemberInfo(MemberInfo memberInfo) {
        // 1. 校验参数：会员ID不能为空
        if (memberInfo.getId() == null) {
            return false;
        }
        // 2. 校验会员是否存在（且未被删除）
        MemberInfo existMember = getById(memberInfo.getId());
        if (existMember == null || existMember.getDeleted() == 1) {
            return false;
        }
        // 3. 非空校验：姓名/生日至少修改一项
        if (!StringUtils.hasText(memberInfo.getName()) && memberInfo.getBirthday() == null) {
            return false;
        }
        // 4. 执行更新（MyBatis-Plus自动忽略null字段，只更新非空值）
        return updateById(memberInfo);
    }

    /**
     * 逻辑删除会员
     */
    @Override
    public boolean deleteMember(Long memberId) {
        // 1. 校验ID
        if (memberId == null) {
            return false;
        }
        // 2. 逻辑删除（MyBatis-Plus自动生成UPDATE ... SET deleted=1 WHERE id=?）
        return removeById(memberId);
    }

    /**
     * 分页查询会员（多条件搜索）
     */
    @Override
    public IPage<MemberInfo> pageQuery(MemberPageQueryDTO queryDTO) {
        // 1. 初始化分页对象（页码从1开始，MyBatis-Plus自动适配）
        Page<MemberInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2. 构建查询条件（LambdaQueryWrapper，避免硬编码字段名）
        LambdaQueryWrapper<MemberInfo> queryWrapper = new LambdaQueryWrapper<>();

        // 条件1：会员ID精准搜索
        if (queryDTO.getMemberId() != null) {
            queryWrapper.eq(MemberInfo::getId, queryDTO.getMemberId());
        }

        // 条件2：会员姓名模糊搜索（支持关键词匹配）
        if (StringUtils.hasText(queryDTO.getMemberName())) {
            queryWrapper.like(MemberInfo::getName, queryDTO.getMemberName());
        }

        // 条件3：会员等级精准搜索
        if (StringUtils.hasText(queryDTO.getMemberLevel())) {
            queryWrapper.eq(MemberInfo::getCurrentLevel, queryDTO.getMemberLevel());
        }

        // 条件4：过滤已逻辑删除的会员
        queryWrapper.eq(MemberInfo::getDeleted, 0);

        // 条件5：按ID降序排列（最新新增的会员在前）
        queryWrapper.orderByDesc(MemberInfo::getId);

        // 3. 执行分页查询
        return page(page, queryWrapper);
    }

    @Override
    public MemberInfo getByUserId(Long userId) {
        MemberInfo memberInfo = baseMapper.selectByUserId(userId);
        if (memberInfo == null) {
            // 兜底查询：用QueryWrapper按user_id查
            QueryWrapper<MemberInfo> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("deleted", 0);
            memberInfo = this.getOne(wrapper);
        }
        return memberInfo;
    }

    // 会员卡判断逻辑
    @Override
    public boolean hasValidMemberCard(Long userId) {
        if (userId == null) {
            return false;
        }
        MemberInfo memberInfo = getByUserId(userId);
        if (memberInfo == null || memberInfo.getDeleted() == 1) {
            return false;
        }
        return "银卡会员".equals(memberInfo.getMemberLevel())
                || "金卡会员".equals(memberInfo.getMemberLevel());
    }

    @Override
    public boolean updateBalance(Long memberId, BigDecimal amount) {
        return baseMapper.reduceBalanceAndAddTotalConsume(memberId, amount) > 0;
    }
}