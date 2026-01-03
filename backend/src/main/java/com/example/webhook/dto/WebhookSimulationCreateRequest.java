package com.example.webhook.dto;

import com.example.webhook.model.WebhookSimulation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Webhook模拟配置创建请求传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookSimulationCreateRequest {

    @NotBlank(message = "名称不能为空")
    private String name;

    @NotBlank(message = "路径不能为空")
    private String path;

    @NotNull(message = "请求方法不能为空")
    private WebhookSimulation.HttpMethod method;

    private String responseBody;

    @NotNull(message = "响应状态码不能为空")
    private Integer responseStatus;

    private Map<String, String> responseHeaders;

    private Integer timeout;
}