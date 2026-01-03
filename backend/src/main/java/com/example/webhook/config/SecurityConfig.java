package com.example.webhook.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Spring Security 配置类
 * 开发环境配置：允许API访问，禁用CSRF
 * 生产环境需要更严格的配置
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF保护，便于API测试
            .csrf().disable()
            // 配置会话管理为无状态
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 配置请求授权
            .authorizeRequests()
                // 允许访问actuator端点
                .antMatchers("/actuator/**").permitAll()
                // 允许访问Swagger UI和API文档
                .antMatchers("/swagger-ui/**", "/v3/api-docs/**", "/webjars/**", "/swagger-resources/**").permitAll()
                // 允许访问API端点（开发环境）
                .antMatchers("/api/**").permitAll()
                // 允许访问Webhook模拟接收端点
                .antMatchers("/webhook-sim/**").permitAll()
                // 其他所有请求需要认证
                .anyRequest().authenticated()
            .and()
            // 启用HTTP基本认证（开发环境使用）
            .httpBasic();
    }
}