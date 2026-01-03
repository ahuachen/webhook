package com.example.webhook.dto;

import com.example.webhook.model.WebhookSimulation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Webhook模拟配置响应传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookSimulationResponse {

    private String id;

    private String name;

    private String path;

    private WebhookSimulation.HttpMethod method;

    private String responseBody;

    private Integer responseStatus;

    private Map<String, String> responseHeaders;

    private Integer timeout;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}