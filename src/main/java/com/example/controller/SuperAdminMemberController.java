package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.common.Result;
import com.example.entity.MemberInfo;
import com.example.entity.SysUser;
import com.example.service.MemberInfoService;
import com.example.service.SysUserService;
import com.example.vo.MemberVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 超级管理员-会员管控控制器
 */
@RestController
@RequestMapping("/superAdmin/member")
public class SuperAdminMemberController {

    @Autowired
    private MemberInfoService memberInfoService;
    @Resource
    private SysUserService sysUserService;

    /**
     * 查询所有会员（跨商家，无隔离）
     */

    /**
     * 查询所有会员（关联member_info，返回余额/等级）
     */
    @GetMapping("/list")
    public Result<List<MemberVO>> getMemberList() {
        // 1. 查询所有普通会员（role=2）
        QueryWrapper<SysUser> userWrapper = new QueryWrapper<>();
        userWrapper.eq("role", 2) // 仅查普通用户
                .orderByAsc("id");
        List<SysUser> userList = sysUserService.list(userWrapper);

        // 2. 关联查询member_info，封装VO
        List<MemberVO> memberVOList = new ArrayList<>();
        for (SysUser user : userList) {
            MemberVO vo = new MemberVO();
            BeanUtils.copyProperties(user, vo);

            // 查询该用户的会员信息
            QueryWrapper<MemberInfo> memberWrapper = new QueryWrapper<>();
            memberWrapper.eq("user_id", user.getId());
            MemberInfo memberInfo = memberInfoService.getOne(memberWrapper);
            vo.setMemberInfo(memberInfo);

            memberVOList.add(vo);
        }
        return Result.success("查询会员成功", memberVOList);
    }
    // 2. 冻结/解冻会员（复用status字段：0=冻结，1=正常）
    @PostMapping("/freeze")
    public Result<String> freezeMember(@RequestParam Long id, @RequestParam Integer status) {
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .eq("role", 2) // 仅修改普通用户
                .set("status", status);
        boolean success = sysUserService.update(updateWrapper);
        if (success) {
            return Result.success(status == 1 ? "解冻成功" : "冻结成功");
        } else {
            return Result.error("操作失败");
        }
    }

    // 修改会员等级/余额（关联member_info）
    @PostMapping("/updateMember")
    public Result<String> updateMember(@RequestBody MemberVO memberVO) {
        try {
            // 1. 更新会员等级/余额（member_info表）
            MemberInfo memberInfo = memberVO.getMemberInfo();
            if (memberInfo == null) {
                memberInfo = new MemberInfo();
                memberInfo.setUserId(memberVO.getId()); // 关联用户ID
            }
            memberInfo.setMemberLevel(memberVO.getMemberInfo().getMemberLevel());
            memberInfo.setBalance(memberVO.getMemberInfo().getBalance());

            // 有则更新，无则新增
            QueryWrapper<MemberInfo> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", memberVO.getId());
            if (memberInfoService.getOne(wrapper) != null) {
                memberInfoService.update(memberInfo, wrapper);
            } else {
                memberInfoService.save(memberInfo);
            }
            return Result.success("修改会员信息成功");
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }
}