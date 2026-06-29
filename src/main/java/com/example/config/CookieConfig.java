package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 适配JDK1.8 + Spring Boot 2.x 的Cookie/跨域配置
 */
@Configuration
public class CookieConfig {

    // 跨域配置（核心：解决Cookie跨域携带）
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
//                        .allowedOrigins("http://127.0.0.1:5500") // 仅允许前端地址
                        .allowedOriginPatterns("*") // 允许所有域名（开发环境）
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true) // 允许携带Cookie
                        .exposedHeaders("Set-Cookie") // 暴露Cookie响应头
                        .maxAge(3600);
            }
        };
    }
}