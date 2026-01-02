package com.example.webhook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * Webhook 调用请求 DTO
 * 用于标准调用接口，支持传入context对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallRequest {

    /**
     * 上下文变量，用于参数替换
     * 支持在Webhook Client配置中通过${varName}格式引用
     */
    private Map<String, Object> context;

    /**
     * 自定义请求头（可选），会覆盖或补充Client配置中的headers
     */
    private Map<String, String> headers;

    /**
     * 自定义请求参数（可选），会覆盖或补充Client配置中的params
     */
    private Map<String, String> params;

    /**
     * 自定义请求体（可选），会替换Client配置中的body
     */
    private String body;

    /**
     * 异步回调URL（可选），仅当Client配置enableAsync=true时有效
     * 会覆盖Client配置中的callbackUrl
     */
    private String callbackUrl;

    /**
     * 异步回调超时时间（可选），仅当Client配置enableAsync=true时有效
     * 会覆盖Client配置中的callbackTimeout
     */
    private Integer callbackTimeout;

    /**
     * 是否跳过重试（可选）
     * 如果为true，则即使Client配置了enableRetry=true，本次调用也不会重试
     */
    private Boolean skipRetry;

    /**
     * 是否强制同步执行（可选）
     * 如果为true，则即使Client配置了enableAsync=true，本次调用也会同步执行
     */
    private Boolean forceSync;

    /**
     * 自定义超时时间（可选），单位：毫秒
     * 会覆盖Client配置中的timeout
     */
    private Integer timeout;

    /**
     * 跟踪ID，用于关联相关调用
     */
    private String traceId;
}