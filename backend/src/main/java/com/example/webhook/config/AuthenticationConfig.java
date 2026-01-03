package com.example.webhook.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 认证配置类
 * 用于配置 Webhook 调用的认证方式
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationConfig {

    /**
     * 是否启用认证
     */
    private Boolean enabled;

    /**
     * 签名算法：HMAC-SHA256、HMAC-SHA1、MD5 等
     */
    private String algorithm;

    /**
     * 签名密钥
     */
    private String secret;

    /**
     * 签名位置：header（请求头）或 query（查询参数）
     */
    private String signaturePosition;

    /**
     * 签名参数名或请求头名称
     */
    private String signatureKey;

    /**
     * 自定义签名脚本（可选）
     */
    private String customScript;

    /**
     * 数据源：用于生成签名的数据模板
     * 支持变量占位符，如 {timestamp}、{nonce}、{userId} 等
     */
    private String dataSource;

    /**
     * 是否包含时间戳
     */
    private Boolean includeTimestamp;

    /**
     * 是否包含随机数
     */
    private Boolean includeNonce;

    /**
     * 请求头白名单（哪些请求头参与签名计算）
     */
    private String headerWhitelist;

    /**
     * 查询参数白名单（哪些查询参数参与签名计算）
     */
    private String paramWhitelist;
}
