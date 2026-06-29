package com.example.config;//解决前端调用后端接口的跨域问题

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

//@Configuration
//public class CorsConfig {
//    @Bean
//    public CorsFilter corsFilter() {
//        CorsConfiguration config = new CorsConfiguration();
//        // 1. 允许的源：指定前端实际运行地址（替换成你的前端地址，不要用*）
//        config.addAllowedOrigin("http://127.0.0.1:5500");
//        // 2. 允许携带凭证（Cookie/Token）
//        config.setAllowCredentials(true);
//        // 3. 允许的请求方法
//        config.addAllowedMethod("*");
//        // 4. 允许的请求头
//        config.addAllowedHeader("*");
//        // 5. 预检请求有效期（可选，减少OPTIONS请求）
//        config.setMaxAge(3600L);
//
//        // 配置生效的接口路径（所有接口）
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//
//        return new CorsFilter(source);
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 1. 允许前端5500端口（测试阶段可直接用*，生产再限制）
        config.addAllowedOriginPattern("*");
        // 2. 必须开启Cookie跨域（前端带credentials: include）
        config.setAllowCredentials(true);
        // 3. 允许所有请求方法（GET/POST/PUT/DELETE等）
        config.addAllowedMethod("*");
        // 4. 允许所有请求头
        config.addAllowedHeader("*");
        // 5. 预检请求缓存时间（减少OPTIONS请求）
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有接口生效
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
