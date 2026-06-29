package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    // 登录方法
    SysUser login(String phone, String password);
}