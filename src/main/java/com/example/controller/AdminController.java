package com.example.controller;

import com.example.common.Result;
import com.example.entity.AdminUser;
import com.example.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.CookieGenerator;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 管理员账号管理控制器
 */
@RestController
@RequestMapping("/merchantAdmin")
@RequiredArgsConstructor

public class AdminController {

    private final AdminUserService adminUserService;


    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            HttpServletResponse response
    ) {
        String result = adminUserService.login(username, password, session);
        if ("success".equals(result)) {
            // 设置Session属性
            session.setAttribute("loginUsername", username);
            session.setAttribute("isLogin", true);
            session.setMaxInactiveInterval(3600);

            // 手动拼接Set-Cookie响应头
            String cookieHeader = String.format(
                    "JSESSIONID=%s; Path=/; Domain=127.0.0.1; Max-Age=3600; HttpOnly; SameSite=None",
                    session.getId()
            );
            response.addHeader("Set-Cookie", cookieHeader);

            return new Result(200, "登录成功", username);
        } else {
            return new Result(400, result, null);
        }

    }

    /**
     * 获取当前登录的用户名
     */
    @GetMapping("/currentUser")
    public Result getCurrentUser(HttpSession session) {
        String username = (String) session.getAttribute("loginUsername");
        if (username != null) {
            return new Result(200, "获取当前用户成功", username);
        } else {
            return new Result(401, "未登录", null);
        }
    }

    /**
     * 新增管理员
     */
    @PostMapping("/add")
    public Result addAdmin(@RequestBody AdminUser adminUser) {
        boolean success = adminUserService.addAdmin(adminUser);
        if (success) {
            return new Result(200, "新增管理员成功", null);
        } else {
            return new Result(400, "新增失败（用户名/密码不能为空）", null);
        }
    }

    /**
     * 修改管理员密码
     */
    @PostMapping("/updatePwd")
    public Result updatePassword(
            @RequestParam Long adminId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword
    ) {
        boolean success = adminUserService.updatePassword(adminId, oldPassword, newPassword);
        if (success) {
            return new Result(200, "密码修改成功", null);
        } else {
            return new Result(400, "修改失败（旧密码错误/参数非法）", null);
        }
    }

    /**
     * 查询所有管理员
     */
    @GetMapping("/list")
    public Result listAllAdmin() {
        List<AdminUser> adminList = adminUserService.listAllAdmin();
        return new Result(200, "查询管理员列表成功", adminList);
    }

    /**
     * 管理员退出登录
     */
    @GetMapping("/logout")
    public Result logout(HttpSession session, HttpServletResponse response) {
        // 1. 销毁Session
        session.invalidate();
        // 2. 清除Cookie（有效期设为0）
        Cookie sessionCookie = new Cookie("JSESSIONID", "");
        sessionCookie.setPath("/");
        sessionCookie.setDomain("127.0.0.1");
        sessionCookie.setMaxAge(0); // 立即删除
        response.addCookie(sessionCookie);
        return new Result(200, "退出成功", null);
    }
}