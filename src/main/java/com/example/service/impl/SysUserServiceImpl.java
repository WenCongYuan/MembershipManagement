package com.example.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.SysUser;
import com.example.mapper.SysUserMapper;
import com.example.service.SysUserService;
import com.example.utils.PasswordUtils;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Override
    public SysUser login(String loginStr, String password) {
        System.out.println("登录参数：" + loginStr + "，密码：" + password);
        SysUser user = null;

        // 1. 先按用户名查，查不到再按手机号查（双登录支持）
        user = baseMapper.selectUserByUsername(loginStr);
        if (user == null) {
            user = baseMapper.selectByPhone(loginStr);
            System.out.println("按手机号查询结果：" + user);
        } else {
            System.out.println("按用户名查询结果：" + user);
        }

        // 2. 用户不存在
        if (user == null) {
            System.out.println("用户不存在");
            return null;
        }

        // 3. 密码校验（BCrypt）
        if (!PasswordUtils.check(password, user.getPassword())) {
            System.out.println("密码错误");
            return null;
        }

        return user;
    }
}