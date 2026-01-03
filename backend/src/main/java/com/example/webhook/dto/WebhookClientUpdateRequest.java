package com.example.webhook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * Webhook 客户端更新请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookClientUpdateRequest {

    @Size(min = 1, max = 100, message = "客户端名称长度必须在1-100个字符之间")
    private String name;

    @Size(max = 500, message = "客户端描述长度不能超过500个字符")
    private String description;

    @Pattern(regexp = "GET|POST|PUT|DELETE|PATCH|HEAD|OPTIONS", message = "HTTP方法必须是有效的HTTP方法")
    private String method;

    @Size(max = 500, message = "请求URL长度不能超过500个字符")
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

    /**
     * 请求头项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeaderItem {
        @NotBlank(message = "请求头键不能为空")
        private String key;

        @NotBlank(message = "请求头值不能为空")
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
        @NotBlank(message = "参数键不能为空")
        private String key;

        @NotBlank(message = "参数值不能为空")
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
        @NotBlank(message = "JSON Path不能为空")
        private String path;

        @NotBlank(message = "字段名称不能为空")
        private String name;

        @NotBlank(message = "字段类型不能为空")
        @Pattern(regexp = "string|number|boolean|object|array", message = "字段类型必须是string、number、boolean、object或array")
        private String type;

        private String defaultValue;
    }
}