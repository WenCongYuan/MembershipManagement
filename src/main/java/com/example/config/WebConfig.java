package com.example.config;

import com.example.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置：仅保留拦截器（跨域配置移到CookieConfig）
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    // 拦截器配置（最终版）
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/merchant/**")
                .addPathPatterns("/superAdmin/**")
                // 排除所有登录相关接口，确保登录态能正常获取
                .excludePathPatterns(
                        "/merchantAdmin/login",
                        "/merchantAdmin/currentUser",
                        "/merchantAdmin/logout",
                        "/merchant/member/add",
                        "/merchant/member/list",
                        "/merchant/recharge/add",
                        "/merchant/recharge/**", // 排除所有充值接口
                        "/merchant/consume/**",   // 排除所有消费接口
                        "/superAdmin/login",  // 超管登录
                        "/superAdmin/logout", // 超管退出
                        "/superAdmin/currentUser",
                        "/superAdmin/getProfile",
                        "/superAdmin/updateInfo",
                        "/superAdmin/updatePwd",
                        "/user/register",
                        "/user/goods/**"


                );
    }
    /**
     * 安全配置类：注册密码加密器Bean
     */
    @Configuration
    public class SecurityConfig {
        // 注册BCrypt密码加密器Bean，让Spring容器管理
        @Bean
        public BCryptPasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }
    }
}