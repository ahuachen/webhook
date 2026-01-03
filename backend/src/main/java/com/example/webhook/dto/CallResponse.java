package com.example.webhook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Webhook 调用响应 DTO
 * 标准调用接口的响应格式
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallResponse {

    /**
     * 调用是否成功
     */
    private boolean success;

    /**
     * 调用记录ID
     */
    private String callRecordId;

    /**
     * HTTP状态码
     */
    private Integer statusCode;

    /**
     * 调用耗时，单位：毫秒
     */
    private Integer duration;

    /**
     * 解析后的数据
     * 如果Webhook Client配置了enableParsing=true，则返回解析后的数据
     * 否则返回原始响应数据
     */
    private Map<String, Object> data;

    /**
     * 原始响应数据（可选）
     */
    private String rawResponse;

    /**
     * 响应头（可选）
     */
    private Map<String, String> headers;

    /**
     * 请求头（用于测试场景）
     */
    private Map<String, String> requestHeaders;

    /**
     * 请求体（用于测试场景）
     */
    private String requestBody;

    /**
     * 错误信息（当success=false时）
     */
    private String errorMessage;

    /**
     * 错误详情（当success=false时）
     */
    private Map<String, Object> errorDetails;

    /**
     * 跟踪ID，用于关联相关调用
     */
    private String traceId;

    /**
     * 调用类型：sync/async
     */
    private String callType;

    /**
     * 是否异步执行
     */
    private boolean async;

    /**
     * 创建成功的响应
     */
    public static CallResponse success(String callRecordId, Integer statusCode, Integer duration,
                                       Map<String, Object> data, String traceId, String callType, boolean async) {
        return CallResponse.builder()
                .success(true)
                .callRecordId(callRecordId)
                .statusCode(statusCode)
                .duration(duration)
                .data(data)
                .traceId(traceId)
                .callType(callType)
                .async(async)
                .build();
    }

    /**
     * 创建成功的响应（带请求信息）
     */
    public static CallResponse success(String callRecordId, Integer statusCode, Integer duration,
                                       Map<String, Object> data, String rawResponse, Map<String, String> headers,
                                       Map<String, String> requestHeaders, String requestBody,
                                       String traceId, String callType, boolean async) {
        return CallResponse.builder()
                .success(true)
                .callRecordId(callRecordId)
                .statusCode(statusCode)
                .duration(duration)
                .data(data)
                .rawResponse(rawResponse)
                .headers(headers)
                .requestHeaders(requestHeaders)
                .requestBody(requestBody)
                .traceId(traceId)
                .callType(callType)
                .async(async)
                .build();
    }

    /**
     * 创建失败的响应
     */
    public static CallResponse failure(String callRecordId, String errorMessage, String traceId, String callType, boolean async) {
        return CallResponse.builder()
                .success(false)
                .callRecordId(callRecordId)
                .errorMessage(errorMessage)
                .traceId(traceId)
                .callType(callType)
                .async(async)
                .build();
    }

    /**
     * 创建失败响应（带错误详情）
     */
    public static CallResponse failure(String callRecordId, String errorMessage, Map<String, Object> errorDetails,
                                       String traceId, String callType, boolean async) {
        return CallResponse.builder()
                .success(false)
                .callRecordId(callRecordId)
                .errorMessage(errorMessage)
                .errorDetails(errorDetails)
                .traceId(traceId)
                .callType(callType)
                .async(async)
                .build();
    }

    /**
     * 创建异步调用响应
     */
    public static CallResponse async(String callRecordId, String traceId) {
        return CallResponse.builder()
                .success(true)
                .callRecordId(callRecordId)
                .traceId(traceId)
                .callType("async")
                .async(true)
                .build();
    }
}