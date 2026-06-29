package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.AdminUser;
import javax.servlet.http.HttpSession;
import java.util.List;

public interface AdminUserService extends IService<AdminUser> {
    /**
     * 管理员登录
     */
    String login(String username, String password, HttpSession session);

    /**
     * 新增管理员
     */
    boolean addAdmin(AdminUser adminUser);

    /**
     * 修改管理员密码
     */
    boolean updatePassword(Long adminId, String oldPassword, String newPassword);

    /**
     * 校验当前登录管理员是否有指定权限
     */
    boolean checkPermission(HttpSession session, String permission);

    /**
     * 查询所有管理员（未删除）
     */
    List<AdminUser> listAllAdmin();
}