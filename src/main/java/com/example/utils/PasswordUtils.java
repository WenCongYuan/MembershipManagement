package com.example.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密/校验工具类（BCrypt不可逆加密）
 * 包路径：com.example.utils
 */
public class PasswordUtils {
    // 静态加密器，全局复用，避免重复创建
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 明文密码加密（如：123456 → 密文）
     * @param rawPassword 明文密码
     * @return 加密后的密文密码
     */
    public static String encrypt(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    /**
     * 校验密码（明文 vs 数据库中的密文）
     * @param rawPassword 登录输入的明文密码
     * @param encodedPassword 数据库存储的密文密码
     * @return true=密码匹配，false=密码不匹配
     */
    public static boolean check(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
