package com.example.webhook.dto;

import com.example.webhook.model.CallRecord;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Webhook 调用记录响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallRecordResponse {

    private String id;

    private String clientId;

    private String clientName;

    private Boolean clientEnabled;

    private String method;

    private String url;

    private String callType; // sync/async

    private String status; // success/failure/pending/timeout

    private Integer statusCode;

    private Integer duration; // 调用耗时，毫秒

    private Integer retryCount;

    private Map<String, String> requestHeaders;

    private Map<String, String> requestParams;

    private String requestBody;

    private Map<String, String> responseHeaders;

    private String responseBody;

    private Map<String, Object> parsedData;

    private Map<String, Object> contextVariables;

    private String errorMessage;

    private List<Map<String, Object>> executionLogs;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 从实体对象转换
     */
    public static CallRecordResponse fromEntity(CallRecord entity) {
        if (entity == null) {
            return null;
        }

        // 解析JSON字符串为Map
        Map<String, String> requestHeaders = parseJsonToMap(entity.getRequestHeaders(), new TypeReference<Map<String, String>>() {});
        Map<String, String> requestParams = parseJsonToMap(entity.getRequestParams(), new TypeReference<Map<String, String>>() {});
        Map<String, String> responseHeaders = parseJsonToMap(entity.getResponseHeaders(), new TypeReference<Map<String, String>>() {});
        Map<String, Object> parsedData = parseJsonToMap(entity.getParsedData(), new TypeReference<Map<String, Object>>() {});
        Map<String, Object> contextVariables = parseJsonToMap(entity.getContextVariables(), new TypeReference<Map<String, Object>>() {});
        List<Map<String, Object>> executionLogs = parseJsonToMap(entity.getExecutionLogs(), new TypeReference<List<Map<String, Object>>>() {});

        return CallRecordResponse.builder()
                .id(entity.getId())
                .clientId(entity.getClient() != null ? entity.getClient().getId() : null)
                .clientName(entity.getClientName())
                .clientEnabled(entity.getClientEnabled())
                .method(entity.getMethod())
                .url(entity.getUrl())
                .callType(entity.getCallType())
                .status(entity.getStatus())
                .statusCode(entity.getStatusCode())
                .duration(entity.getDuration())
                .retryCount(entity.getRetryCount())
                .requestHeaders(requestHeaders)
                .requestParams(requestParams)
                .requestBody(entity.getRequestBody())
                .responseHeaders(responseHeaders)
                .responseBody(entity.getResponseBody())
                .parsedData(parsedData)
                .contextVariables(contextVariables)
                .errorMessage(entity.getErrorMessage())
                .executionLogs(executionLogs)
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * 解析JSON字符串为Map
     */
    private static <T> T parseJsonToMap(String json, TypeReference<T> typeReference) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (Exception e) {
            // 解析失败时返回空Map
            return null;
        }
    }

    /**
     * 检查调用是否成功
     */
    public boolean isSuccessful() {
        return "success".equals(status);
    }

    /**
     * 检查调用是否完成
     */
    public boolean isCompleted() {
        return "success".equals(status) || "failure".equals(status) || "timeout".equals(status);
    }

    /**
     * 获取调用摘要
     */
    public String getCallSummary() {
        return String.format("CallRecord[client=%s, status=%s, duration=%dms, statusCode=%d]",
                clientName, status, duration != null ? duration : 0, statusCode != null ? statusCode : 0);
    }

    /**
     * 获取执行时间（毫秒）
     */
    public Long getExecutionTimeInMillis() {
        if (duration != null) {
            return duration.longValue();
        }
        return null;
    }
}