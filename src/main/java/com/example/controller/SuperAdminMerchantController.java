package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.common.Result;
import com.example.entity.SysUser;
import com.example.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 超级管理员-商家管理控制器
 */
@RestController
@RequestMapping("/superAdmin/merchant")
public class SuperAdminMerchantController {

    @Autowired
    private SysUserService sysUserService;

    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 查询所有商家管理员（role=1）
     */
    // 1. 查询所有商家管理员（role=1）
    @GetMapping("/list")
    public Result<List<SysUser>> getMerchantList() {
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role", 1) // 仅查商家管理员
                .orderByAsc("id");
        List<SysUser> merchantList = sysUserService.list(queryWrapper);
        return Result.success("查询商家管理员成功", merchantList);
    }

    // 2. 启用/禁用商家管理员
    @PostMapping("/changeStatus")
    public Result<String> changeStatus(@RequestParam Long id, @RequestParam Integer status) {
        // '0=禁用，1=启用';
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .eq("role", 1) // 仅修改商家管理员
                .set("status", status);
        boolean success = sysUserService.update(updateWrapper);
        if (success) {
            return Result.success(status == 1 ? "启用成功" : "禁用成功");
        } else {
            return Result.error("操作失败");
        }
    }

    // 3. 重置商家管理员密码（重置为123456，BCrypt加密）
    @PostMapping("/resetPassword")
    public Result<String> resetPassword(@RequestParam Long id) {
        String newPassword = passwordEncoder.encode("123456");
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id)
                .eq("role", 1) // 仅重置商家管理员
                .set("password", newPassword);
        boolean success = sysUserService.update(updateWrapper);
        if (success) {
            return Result.success("密码重置成功（新密码：123456）");
        } else {
            return Result.error("密码重置失败");
        }
    }
}