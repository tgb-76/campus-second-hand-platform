package com.campus.market;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

/** 校园二手物品交易平台 启动类（登录鉴权使用 JWT，禁用 Security 默认表单页） */
@SpringBootApplication(exclude = SecurityAutoConfiguration.class)
public class MarketApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarketApplication.class, args);
    }
}
