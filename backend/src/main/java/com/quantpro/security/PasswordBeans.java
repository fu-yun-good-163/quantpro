package com.quantpro.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** 仅引入密码哈希 Bean（不启用完整 Spring Security 过滤器链）。 */
@Configuration
public class PasswordBeans {

    /** BCrypt 强度默认 10，用于注册/登录密码哈希。 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
