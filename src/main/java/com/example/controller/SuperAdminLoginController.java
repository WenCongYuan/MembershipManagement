package com.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.common.Result;
import com.example.entity.SysUser;
import com.example.service.SysUserService;
import com.example.utils.PasswordUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Optional;

/**
 * 超级管理员控制器（登录 + 个人信息 + 退出登录）
 */
@RestController
@RequestMapping("/superAdmin")
@CrossOrigin(origins = "http://127.0.0.1:5500", allowCredentials = "true")
public class SuperAdminLoginController {

    private final SysUserService sysUserService;
    private final BCryptPasswordEncoder passwordEncoder;

    // 构造器注入
    public SuperAdminLoginController(SysUserService sysUserService, BCryptPasswordEncoder passwordEncoder) {
        this.sysUserService = sysUserService;
        this.passwordEncoder = passwordEncoder;
    }

    // 登录接口
    @PostMapping("/login")
    public Result<String> login(
            @RequestParam String username,
            @RequestParam String password,
            HttpServletResponse response) {

        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .eq("role", 0);

        SysUser user = sysUserService.getOne(queryWrapper);

        if (user == null) {
            return Result.error("超级管理员账号不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("密码错误");
        }

        Cookie cookie = new Cookie("superAdminToken", user.getUsername() + "|" + System.currentTimeMillis());
        cookie.setPath("/");
        cookie.setMaxAge(3600 * 24);
        cookie.setHttpOnly(false);
        response.addCookie(cookie);

        return Result.success("登录成功", user.getUsername());
    }

    // 获取当前登录用户名
    @GetMapping("/currentUser")
    public Result<String> currentUser(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Result.error("未登录");
        }

        Optional<Cookie> tokenCookie = Arrays.stream(cookies)
                .filter(c -> "superAdminToken".equals(c.getName()))
                .findFirst();

        if (!tokenCookie.isPresent()) {
            return Result.error("登录态失效");
        }

        Cookie cookie = tokenCookie.get();
        String token = cookie.getValue();
        String username = token.split("\\|")[0];

        SysUser user = sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("username", username)
                .eq("role", 0));
        if (user == null) {
            return Result.error("用户不存在");
        }
        return new Result<>(200, "获取用户成功", username, true);
    }

    // 退出登录
    @GetMapping("/logout")
    public Result<String> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("superAdminToken", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return Result.success("退出登录成功", null);
    }

    // 个人信息模块
    /**
     * 获取超级管理员完整信息（对象）
     */
    @GetMapping("/getProfile")
    public Result<SysUser> getProfile(HttpServletRequest request) {
        String username = getCurrentUsername(request);
        if (username == null) {
            return Result.unauthorized("请先登录");
        }

        SysUser user = sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("username", username)
                .eq("role", 0));
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 脱敏：不返回密码
        user.setPassword(null);
        return Result.success("获取信息成功", user);
    }

    /**
     * 修改用户名
     */
    @PostMapping("/updateInfo")
    public Result<String> updateInfo(HttpServletRequest request, @RequestParam String username) {
        String loginUsername = getCurrentUsername(request);
        if (loginUsername == null) {
            return Result.unauthorized("登录失效");
        }
        if (username.trim().isEmpty()) {
            return Result.badRequest("用户名不能为空");
        }

        SysUser user = sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("username", loginUsername)
                .eq("role", 0));
        user.setUsername(username);
        sysUserService.updateById(user);

        return Result.success("修改成功");
    }

    /**
     * 修改密码
     */
    @PostMapping("/updatePwd")
    public Result<String> updatePwd(
            HttpServletRequest request,
            @RequestParam String oldPwd,
            @RequestParam String newPwd,
            @RequestParam String confirmPwd) {

        String loginUsername = getCurrentUsername(request);
        if (loginUsername == null) {
            return Result.unauthorized("登录失效");
        }

        if (newPwd.length() < 6 || !newPwd.equals(confirmPwd)) {
            return Result.badRequest("密码格式错误或两次密码不一致");
        }

        SysUser user = sysUserService.getOne(new QueryWrapper<SysUser>()
                .eq("username", loginUsername)
                .eq("role", 0));

        // 校验旧密码
        if (!PasswordUtils.check(oldPwd, user.getPassword())) {
            return Result.badRequest("旧密码错误");
        }

        // 加密新密码
        user.setPassword(PasswordUtils.encrypt(newPwd));
        sysUserService.updateById(user);
        return Result.success("密码修改成功，请重新登录");
    }

    // 通用工具方法：从Cookie获取当前用户名
    private String getCurrentUsername(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        Optional<Cookie> tokenCookie = Arrays.stream(cookies)
                .filter(c -> "superAdminToken".equals(c.getName()))
                .findFirst();
        if (!tokenCookie.isPresent()) {
            return null;
        }
        String token = tokenCookie.get().getValue();
        return token.split("\\|")[0];
    }
}