package com.ynet.webhook.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Webhook 客户端配置实体
 *
 * 核心功能：
 * - 定义HTTP请求的目标URL、方法、头部等基本信息
 * - 支持请求模板和变量替换机制
 * - 集成多种认证方式（签名、Basic Auth、OAuth2）
 * - 提供重试机制和超时配置
 * - 支持响应解析和异步回调
 *
 * 使用说明：
 * 1. 通过name和description标识客户端用途
 * 2. 配置HTTP方法（GET/POST/PUT/DELETE）和目标URL
 * 3. 设置headers和body模板，支持变量占位符（如{timestamp}）
 * 4. 配置authenticationConfig实现请求认证
 * 5. 可选配置parsingRules解析响应数据
 */
@Entity
@Table(name = "webhook_client")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class WebhookClient {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "method", length = 10, nullable = false)
    private String method; // HTTP方法：GET, POST, PUT, DELETE等

    @Column(name = "url", length = 500, nullable = false)
    private String url;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "timeout", nullable = false)
    private Integer timeout = 30000; // 超时时间，单位：毫秒

    @Column(name = "enable_retry", nullable = false)
    private Boolean enableRetry = false;

    @Column(name = "max_retry_count", nullable = false)
    private Integer maxRetryCount = 3;

    @Column(name = "retry_interval", nullable = false)
    private Integer retryInterval = 5000; // 重试间隔，单位：毫秒

    @Column(name = "content_type", length = 100, nullable = false)
    private String contentType = "application/json";

    @Column(name = "headers", columnDefinition = "TEXT")
    private String headers; // JSON格式的请求头

    @Column(name = "body", columnDefinition = "TEXT")
    private String body; // 请求体

    @Column(name = "params", columnDefinition = "TEXT")
    private String params; // JSON格式的请求参数

    @Column(name = "enable_parsing", nullable = false)
    private Boolean enableParsing = false;

    @Column(name = "parsing_rules", columnDefinition = "TEXT")
    private String parsingRules; // JSON格式的解析规则

    @Column(name = "enable_async", nullable = false)
    private Boolean enableAsync = false;

    @Column(name = "callback_url", length = 500)
    private String callbackUrl;

    @Column(name = "callback_timeout")
    private Integer callbackTimeout = 30000;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "authentication_config", columnDefinition = "TEXT")
    private String authenticationConfig; // JSON格式的认证配置

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 业务方法：验证配置是否有效
    public boolean isValid() {
        return name != null && !name.trim().isEmpty()
                && method != null && !method.trim().isEmpty()
                && url != null && !url.trim().isEmpty()
                && timeout != null && timeout > 0
                && maxRetryCount != null && maxRetryCount >= 0
                && retryInterval != null && retryInterval >= 0;
    }

    // 业务方法：检查是否支持重试
    public boolean supportsRetry() {
        return Boolean.TRUE.equals(enableRetry) && maxRetryCount != null && maxRetryCount > 0;
    }

    // 业务方法：获取完整配置信息
    public String getConfigSummary() {
        return String.format("WebhookClient[name=%s, method=%s, url=%s, enabled=%s]",
                name, method, url, enabled);
    }
}