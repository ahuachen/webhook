package com.ynet.webhook.dto;

import com.ynet.webhook.model.WebhookClient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Webhook 客户端响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookClientResponse {

    private String id;

    private String name;

    private String description;

    private String method;

    private String url;

    private Boolean enabled;

    private Integer timeout;

    private Boolean enableRetry;

    private Integer maxRetryCount;

    private Integer retryInterval;

    private String contentType;

    private List<HeaderItem> headers;

    private String body;

    private List<ParamItem> params;

    private Boolean enableParsing;

    private List<ParsingRule> parsingRules;

    private Boolean enableAsync;

    private String callbackUrl;

    private Integer callbackTimeout;

    private String authenticationConfig;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 变量映射，key：变量名称，value：变量类型
     * 从 body JSON 字符串中提取的变量占位符，例如 ${pageSize}
     */
    private Map<String, String> variables;

    /**
     * 从实体对象转换
     */
    public static WebhookClientResponse fromEntity(WebhookClient entity) {
        if (entity == null) {
            return null;
        }

        List<HeaderItem> headerItems = null;
        if (entity.getHeaders() != null) {
            try {
                // 假设headers是JSON字符串，这里简单转换
                // 实际实现中需要JSON解析
                headerItems = Collections.emptyList();
            } catch (Exception e) {
                headerItems = Collections.emptyList();
            }
        }

        List<ParamItem> paramItems = null;
        if (entity.getParams() != null) {
            try {
                // 假设params是JSON字符串，这里简单转换
                paramItems = Collections.emptyList();
            } catch (Exception e) {
                paramItems = Collections.emptyList();
            }
        }

        List<ParsingRule> parsingRules = null;
        if (entity.getParsingRules() != null) {
            try {
                // 假设parsingRules是JSON字符串，这里简单转换
                parsingRules = Collections.emptyList();
            } catch (Exception e) {
                parsingRules = Collections.emptyList();
            }
        }

        return WebhookClientResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .method(entity.getMethod())
                .url(entity.getUrl())
                .enabled(entity.getEnabled())
                .timeout(entity.getTimeout())
                .enableRetry(entity.getEnableRetry())
                .maxRetryCount(entity.getMaxRetryCount())
                .retryInterval(entity.getRetryInterval())
                .contentType(entity.getContentType())
                .headers(headerItems)
                .body(entity.getBody())
                .params(paramItems)
                .enableParsing(entity.getEnableParsing())
                .parsingRules(parsingRules)
                .enableAsync(entity.getEnableAsync())
                .callbackUrl(entity.getCallbackUrl())
                .callbackTimeout(entity.getCallbackTimeout())
                .authenticationConfig(entity.getAuthenticationConfig())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .variables(Collections.emptyMap()) // 默认空map，后续在业务逻辑中填充
                .build();
    }

    /**
     * 请求头项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeaderItem {
        private String key;
        private String value;
    }

    /**
     * 请求参数项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParamItem {
        private String key;
        private String value;
    }

    /**
     * 解析规则
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParsingRule {
        private String path;
        private String name;
        private String type;
        private String defaultValue;
    }
}