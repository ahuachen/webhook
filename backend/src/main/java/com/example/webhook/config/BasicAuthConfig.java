package com.example.webhook.config;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Basic Auth认证配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class BasicAuthConfig extends AuthenticationConfigWrapper {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;
}