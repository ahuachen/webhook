package com.example.webhook.config;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * OAuth2认证配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2Config extends AuthenticationConfigWrapper {

    /**
     * OAuth2授权类型
     */
    private String grantType;

    /**
     * 客户端ID
     */
    private String clientId;

    /**
     * 客户端密钥
     */
    private String clientSecret;

    /**
     * Token端点URL
     */
    private String tokenUrl;

    /**
     * 权限范围
     */
    private String scope;

    /**
     * 访问令牌（运行时使用）
     */
    private transient String accessToken;

    /**
     * 令牌类型
     */
    private transient String tokenType = "Bearer";

    /**
     * 令牌过期时间
     */
    private transient Long expiresAt;
}