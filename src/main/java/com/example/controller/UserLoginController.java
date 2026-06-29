package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.common.Result;
import com.example.entity.SysUser;
import com.example.service.SysUserService;
import com.example.utils.PasswordUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Optional;

/**
 * 用户端登录控制器（role=2 用户/会员）
 */
@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class UserLoginController {

    private final SysUserService sysUserService;

    // 构造器注入
    public UserLoginController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    // 1. 用户登录接口（手机号登录，role=2）
    @PostMapping("/login")
    public Result<String> login(
            @RequestParam String phone,
            @RequestParam String password,
            HttpServletResponse response) {

        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone)
                .eq("role", 2);

        SysUser user = sysUserService.getOne(queryWrapper);

        if (user == null) {
            return Result.error("手机号未注册"); // 提示语优化
        }

        if (!PasswordUtils.check(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        // 设置用户登录Cookie
        Cookie cookie = new Cookie("userToken", user.getPhone() + "_" + System.currentTimeMillis());
        cookie.setPath("/");
        cookie.setMaxAge(3600 * 24);
        cookie.setHttpOnly(false);
        response.addCookie(cookie);

        // 存储用户ID到localStorage用（返回phone）
        return Result.success("登录成功", user.getId() + "_" + user.getPhone());
    }



    // 3. 退出登录（清除Cookie）
    @GetMapping("/logout")
    public Result<String> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("userToken", "");
        cookie.setPath("/");
        cookie.setMaxAge(0); // 立即失效
        response.addCookie(cookie);
        return Result.success("退出登录成功");
    }
}