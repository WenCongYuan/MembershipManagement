package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.constant.PermissionConstant;
import com.example.entity.AdminUser;
import com.example.mapper.AdminUserMapper;
import com.example.service.AdminUserService;
import com.example.utils.PasswordUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
public class AdminUserServiceImpl extends ServiceImpl<AdminUserMapper, AdminUser> implements AdminUserService {

    /**
     * 管理员登录
     */

    @Override
    public String login(String username, String password, HttpSession session) {

        // 1. 参数校验
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return "用户名/密码不能为空";
        }

        // 2. 查询管理员
        AdminUser admin = baseMapper.selectByUsername(username);
        if (admin == null) {
            admin = baseMapper.selectByPhone(username); // 用 username 变量传手机号
        }
        // 3. 用户不存在
        if (admin == null) {
            return "管理员不存在";
        }

        // 4. 校验密码
        if (!PasswordUtils.check(password, admin.getPassword())) {
            return "密码错误";
        }

        // 5. 登录成功，存入session
        session.setAttribute("loginAdmin", admin);
        session.setAttribute("adminRole", admin.getRole());
        return "success";
    }

    /**
     * 新增管理员
     */
    @Override
    public boolean addAdmin(AdminUser adminUser) {
        // 1. 校验参数
        if (!StringUtils.hasText(adminUser.getUsername()) || !StringUtils.hasText(adminUser.getPassword())) {
            return false;
        }
        // 2. 校验角色合法性
        if (!PermissionConstant.ROLE_ADMIN.equals(adminUser.getRole()) && !PermissionConstant.ROLE_OPERATOR.equals(adminUser.getRole())) {
            adminUser.setRole(PermissionConstant.ROLE_OPERATOR); // 默认普通操作员
        }
        // 3. 密码加密
        adminUser.setPassword(PasswordUtils.encrypt(adminUser.getPassword()));
        // 4. 新增
        return save(adminUser);
    }

    /**
     * 修改密码
     */
    @Override
    public boolean updatePassword(Long adminId, String oldPassword, String newPassword) {
        // 1. 校验参数
        if (adminId == null || !StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return false;
        }
        // 2. 查询管理员
        AdminUser admin = getById(adminId);
        if (admin == null) {
            return false;
        }
        // 3. 校验旧密码
        if (!PasswordUtils.check(oldPassword, admin.getPassword())) {
            return false;
        }
        // 4. 加密新密码并更新
        admin.setPassword(PasswordUtils.encrypt(newPassword));
        return updateById(admin);
    }

    /**
     * 权限校验
     */
    @Override
    public boolean checkPermission(HttpSession session, String permission) {
        // 1. 未登录，无权限
        Object roleObj = session.getAttribute("adminRole");
        if (roleObj == null) {
            return false;
        }
        String role = roleObj.toString();

        // 2. 超级管理员拥有所有权限
        if (PermissionConstant.ROLE_ADMIN.equals(role)) {
            return true;
        }

        // 3. 普通操作员无以下权限
        switch (permission) {
            case PermissionConstant.PERMISSION_DELETE_MEMBER:
            case PermissionConstant.PERMISSION_UPDATE_DISCOUNT:
            case PermissionConstant.PERMISSION_MANAGE_ADMIN:
                return false;
            default: // 基础操作（查询/充值/消费）有权限
                return true;
        }
    }

    /**
     * 查询所有管理员
     */
    @Override
    public List<AdminUser> listAllAdmin() {
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminUser::getDeleted, 0)
                .orderByDesc(AdminUser::getId);
        return list(wrapper);
    }
}