package com.jingnan.config;

import com.jingnan.common.Fmt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 基础 Bean 配置。
 */
@Configuration
public class AppConfig {

    /** BCrypt 密码加密器：数据库中不保存明文密码 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 模板中通过 ${@fmt.dt(...)} 格式化日期 */
    @Bean("fmt")
    public Fmt fmt() {
        return new Fmt();
    }
}



