package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.common.Result;
import com.example.entity.AdminUser;
import com.example.entity.MemberInfo;
import com.example.entity.SysUser;
import com.example.service.AdminUserService;
import com.example.service.MemberInfoService;
import com.example.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 超级管理员-全局数据统计控制器
 */
@RestController
@RequestMapping("/superAdmin/data")
public class SuperAdminDataController {

    // 优化：使用构造器注入解决字段注入警告（可选，也可保留@Autowired）
    private final SysUserService sysUserService;
    private final MemberInfoService memberInfoService;

    @Autowired
    private AdminUserService adminUserService;

    @Autowired
    public SuperAdminDataController(SysUserService sysUserService, MemberInfoService memberInfoService) {
        this.sysUserService = sysUserService;
        this.memberInfoService = memberInfoService;
    }

    /**
     * 统计全平台核心数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverviewData() {
        Map<String, Object> dataMap = new HashMap<>();

        // 1. 总会员数：role=2的用户数
        QueryWrapper<SysUser> memberWrapper = new QueryWrapper<>();
        memberWrapper.eq("role", 2);
        long totalMember = sysUserService.count(memberWrapper);
        dataMap.put("totalMember", totalMember);

        // 2. 冻结会员数：role=2 且 status=0
        QueryWrapper<SysUser> freezeMemberWrapper = new QueryWrapper<>();
        freezeMemberWrapper.eq("role", 2).eq("status", 0);
        long freezeMember = sysUserService.count(freezeMemberWrapper);
        dataMap.put("freezeMember", freezeMember);

        // 3. 商家数量：role=1的用户数
        QueryWrapper<SysUser> merchantWrapper = new QueryWrapper<>();
        merchantWrapper.eq("role", 1);
        long totalMerchant = sysUserService.count(merchantWrapper);
        dataMap.put("totalMerchant", totalMerchant);

        // 4. 总充值金额：member_info表total_recharge总和
        QueryWrapper<MemberInfo> rechargeWrapper = new QueryWrapper<>();
        rechargeWrapper.select("IFNULL(SUM(total_recharge), 0) as totalRecharge");
        List<Map<String, Object>> rechargeList = memberInfoService.listMaps(rechargeWrapper);
        BigDecimal totalRecharge = new BigDecimal(rechargeList.get(0).get("totalRecharge").toString());
        dataMap.put("totalRecharge", totalRecharge);

        // 5. 总消费金额：member_info表total_consume总和
        QueryWrapper<MemberInfo> consumeWrapper = new QueryWrapper<>();
        consumeWrapper.select("IFNULL(SUM(total_consume), 0) as totalConsume");
        List<Map<String, Object>> consumeList = memberInfoService.listMaps(consumeWrapper);
        BigDecimal totalConsume = new BigDecimal(consumeList.get(0).get("totalConsume").toString());
        dataMap.put("totalConsume", totalConsume);

        return Result.success("查询全局数据成功", dataMap);
    }

    /**
     * 查询所有管理员（admin_user原有操作员 + sys_user商家管理员）
     */
    @GetMapping("/allAdminList")
    public Result<List<Map<String, Object>>> getAllAdminList() {
        List<Map<String, Object>> allAdminList = new ArrayList<>();

        // 1. 查询admin_user原有管理员（系统超级管理员/普通操作员）
        QueryWrapper<AdminUser> adminWrapper = new QueryWrapper<>();
        List<AdminUser> adminUserList = adminUserService.list(adminWrapper);
        for (AdminUser admin : adminUserList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", admin.getId());
            map.put("username", admin.getUsername());
            map.put("role", admin.getRole());
            map.put("roleName", "0".equals(admin.getRole()) ? "系统超级管理员" : "普通操作员");
            map.put("source", "admin_user"); // 标记来源表
            allAdminList.add(map);
        }

        // 2. 查询sys_user中的商家管理员（role=1），并关联到列表
        QueryWrapper<SysUser> merchantWrapper = new QueryWrapper<>();
        merchantWrapper.eq("role", 1);
        List<SysUser> merchantList = sysUserService.list(merchantWrapper);
        for (SysUser merchant : merchantList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", merchant.getId());
            map.put("username", merchant.getUsername());
            map.put("role", 1); // 统一标记为商家管理员
            map.put("roleName", "商家管理员");
            map.put("source", "sys_user"); // 标记来源表
            allAdminList.add(map);
        }

        return Result.success("查询所有管理员成功", allAdminList);
    }
}