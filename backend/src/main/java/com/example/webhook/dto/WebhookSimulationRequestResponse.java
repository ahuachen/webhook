package com.example.webhook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Webhook模拟接收请求响应传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookSimulationRequestResponse {

    private String id;

    private String simulationId;

    private String requestMethod;

    private String requestUrl;

    private Map<String, String> requestHeaders;

    private String requestQueryParams;

    private String requestBody;

    private Integer responseStatus;

    private Map<String, String> responseHeaders;

    private String responseBody;

    private LocalDateTime receivedAt;
}