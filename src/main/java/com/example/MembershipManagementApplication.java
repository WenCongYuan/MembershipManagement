package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
// 专门扫描Mapper接口（必须用@MapperScan，不能用@ComponentScan）
@MapperScan("com.example.mapper")
@EnableTransactionManagement // 关键：开启事务管理
public class MembershipManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(MembershipManagementApplication.class, args);
    }
}