package com.example.webhook.controller;

import com.example.webhook.dto.ApiResponse;
import com.example.webhook.dto.CallRequest;
import com.example.webhook.dto.CallResponse;
import com.example.webhook.engine.CallExecutor;
import com.example.webhook.model.WebhookClient;
import com.example.webhook.repository.WebhookClientRepository;
import com.example.webhook.service.WebhookClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Webhook 标准调用接口控制器
 * 提供标准化的Webhook调用接口，支持变量替换和响应解析
 */
@Slf4j
@RestController
@RequestMapping("/api/webhook-calls")
@RequiredArgsConstructor
@Tag(name = "WebhookCall", description = "Webhook标准调用接口")
@Validated
public class WebhookCallController {

    private final WebhookClientService webhookClientService;
    private final WebhookClientRepository webhookClientRepository;
    private final CallExecutor callExecutor;

    @PostMapping("/{clientId}")
    @Operation(summary = "执行Webhook调用", description = "根据Webhook客户端配置执行调用，支持变量替换和响应解析")
    public ResponseEntity<ApiResponse<CallResponse>> executeWebhookCall(
            @PathVariable String clientId,
            @Valid @RequestBody CallRequest callRequest) {
        log.info("POST /api/webhook-calls/{} - Executing webhook call", clientId);

        try {
            // 获取Webhook客户端配置
            WebhookClient webhookClient = webhookClientRepository.findById(clientId)
                    .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + clientId));

            // 检查客户端是否启用
            if (Boolean.FALSE.equals(webhookClient.getEnabled())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Webhook客户端已禁用"));
            }

            // 执行调用
            CallResponse response = callExecutor.execute(webhookClient, callRequest);
            return ResponseEntity.ok(ApiResponse.success(response, "调用执行成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error executing webhook call: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("执行Webhook调用时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/by-name/{clientName}")
    @Operation(summary = "根据名称执行Webhook调用", description = "根据Webhook客户端名称执行调用")
    public ResponseEntity<ApiResponse<CallResponse>> executeWebhookCallByName(
            @PathVariable String clientName,
            @Valid @RequestBody CallRequest callRequest) {
        log.info("POST /api/webhook-calls/by-name/{} - Executing webhook call by name", clientName);

        try {
            // 根据名称获取Webhook客户端配置
            WebhookClient webhookClient = webhookClientRepository.findByName(clientName)
                    .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + clientName));

            // 检查客户端是否启用
            if (Boolean.FALSE.equals(webhookClient.getEnabled())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Webhook客户端已禁用"));
            }

            // 执行调用
            CallResponse response = callExecutor.execute(webhookClient, callRequest);
            return ResponseEntity.ok(ApiResponse.success(response, "调用执行成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error executing webhook call by name: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("执行Webhook调用时发生错误: " + e.getMessage()));
        }
    }

    @GetMapping("/async-result/{callRecordId}")
    @Operation(summary = "获取异步调用结果", description = "根据调用记录ID获取异步调用的结果")
    public ResponseEntity<ApiResponse<CallResponse>> getAsyncResult(@PathVariable String callRecordId) {
        log.info("GET /api/webhook-calls/async-result/{} - Getting async result", callRecordId);

        try {
            CallResponse response = callExecutor.getAsyncResult(callRecordId);
            return ResponseEntity.ok(ApiResponse.success(response, "获取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error getting async result: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取异步调用结果时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/retry/{callRecordId}")
    @Operation(summary = "重试失败的调用")
    public ResponseEntity<ApiResponse<CallResponse>> retryCall(@PathVariable String callRecordId) {
        log.info("POST /api/webhook-calls/retry/{} - Retrying call", callRecordId);

        try {
            CallResponse response = callExecutor.retryCall(callRecordId);
            return ResponseEntity.ok(ApiResponse.success(response, "重试成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error retrying call: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("重试调用时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/cancel/{callRecordId}")
    @Operation(summary = "取消待处理的异步调用")
    public ResponseEntity<ApiResponse<Boolean>> cancelAsyncCall(@PathVariable String callRecordId) {
        log.info("POST /api/webhook-calls/cancel/{} - Cancelling async call", callRecordId);

        try {
            boolean cancelled = callExecutor.cancelAsyncCall(callRecordId);
            return ResponseEntity.ok(ApiResponse.success(cancelled, cancelled ? "取消成功" : "取消失败"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error cancelling async call: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("取消异步调用时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/test/{clientId}")
    @Operation(summary = "测试Webhook客户端配置")
    public ResponseEntity<ApiResponse<CallResponse>> testWebhookClient(
            @PathVariable String clientId,
            @Valid @RequestBody(required = false) CallRequest testRequest) {
        log.info("POST /api/webhook-calls/test/{} - Testing webhook client", clientId);

        try {
            // 获取Webhook客户端配置
            WebhookClient webhookClient = webhookClientRepository.findById(clientId)
                    .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + clientId));

            // 如果未提供测试请求，创建默认请求
            if (testRequest == null) {
                testRequest = CallRequest.builder()
                        .context(Collections.singletonMap("test", "test data"))
                        .forceSync(true)
                        .build();
            } else {
                // 确保测试调用为同步执行，除非用户明确指定forceSync=false
                if (testRequest.getForceSync() == null) {
                    // 创建新的CallRequest对象，设置forceSync=true
                    testRequest = CallRequest.builder()
                            .context(testRequest.getContext())
                            .headers(testRequest.getHeaders())
                            .params(testRequest.getParams())
                            .body(testRequest.getBody())
                            .callbackUrl(testRequest.getCallbackUrl())
                            .callbackTimeout(testRequest.getCallbackTimeout())
                            .skipRetry(testRequest.getSkipRetry())
                            .forceSync(true) // 测试时默认强制同步执行
                            .timeout(testRequest.getTimeout())
                            .traceId(testRequest.getTraceId())
                            .build();
                }
            }

            // 执行测试调用
            CallResponse response = callExecutor.execute(webhookClient, testRequest);
            return ResponseEntity.ok(ApiResponse.success(response, "测试成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error testing webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("测试Webhook客户端时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/validate/{clientId}")
    @Operation(summary = "验证Webhook客户端配置")
    public ResponseEntity<ApiResponse<CallExecutor.ValidationResult>> validateWebhookClient(@PathVariable String clientId) {
        log.info("POST /api/webhook-calls/validate/{} - Validating webhook client", clientId);

        try {
            // 获取Webhook客户端配置
            WebhookClient webhookClient = webhookClientRepository.findById(clientId)
                    .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + clientId));

            // 验证配置
            CallExecutor.ValidationResult result = callExecutor.validateClient(webhookClient);
            return ResponseEntity.ok(ApiResponse.success(result, result.isValid() ? "验证通过" : "验证失败"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error validating webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("验证Webhook客户端时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/quick-call")
    @Operation(summary = "快速调用", description = "无需预先配置Webhook客户端的快速调用接口")
    public ResponseEntity<ApiResponse<CallResponse>> quickCall(
            @RequestParam String method,
            @RequestParam String url,
            @RequestBody(required = false) String body,
            @RequestParam(required = false) Map<String, String> headers) {
        log.info("POST /api/webhook-calls/quick-call - Quick call: {} {}", method, url);

        try {
            // 创建临时Webhook客户端配置
            WebhookClient tempClient = WebhookClient.builder()
                    .id("quick-call-temp")
                    .name("Quick Call - " + System.currentTimeMillis())
                    .method(method)
                    .url(url)
                    .enabled(true)
                    .timeout(30000)
                    .enableRetry(false)
                    .enableParsing(false)
                    .enableAsync(false)
                    .build();

            // 创建调用请求
            CallRequest callRequest = CallRequest.builder()
                    .body(body)
                    .headers(headers)
                    .forceSync(true)
                    .build();

            // 执行调用
            CallResponse response = callExecutor.execute(tempClient, callRequest);
            return ResponseEntity.ok(ApiResponse.success(response, "快速调用成功"));
        } catch (Exception e) {
            log.error("Error in quick call: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("快速调用时发生错误: " + e.getMessage()));
        }
    }

    @GetMapping("/health/{clientId}")
    @Operation(summary = "检查Webhook客户端健康状态", description = "通过发送测试请求检查Webhook客户端的可用性")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkHealth(@PathVariable String clientId) {
        log.info("GET /api/webhook-calls/health/{} - Checking health", clientId);

        try {
            // 获取Webhook客户端配置
            WebhookClient webhookClient = webhookClientRepository.findById(clientId)
                    .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + clientId));

            // 创建健康检查请求
            CallRequest healthRequest = CallRequest.builder()
                    .context(Collections.singletonMap("healthCheck", true))
                    .forceSync(true)
                    .timeout(5000) // 健康检查超时时间较短
                    .build();

            // 执行健康检查
            CallResponse response = callExecutor.execute(webhookClient, healthRequest);

            Map<String, Object> healthInfo = new HashMap<>();
            healthInfo.put("clientId", clientId);
            healthInfo.put("clientName", webhookClient.getName());
            healthInfo.put("enabled", webhookClient.getEnabled());
            healthInfo.put("healthCheckSuccess", response.isSuccess());
            healthInfo.put("statusCode", response.getStatusCode());
            healthInfo.put("duration", response.getDuration());
            healthInfo.put("timestamp", System.currentTimeMillis());

            if (response.isSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(healthInfo, "健康检查通过"));
            } else {
                healthInfo = new HashMap<>();
                healthInfo.put("clientId", clientId);
                healthInfo.put("clientName", webhookClient.getName());
                healthInfo.put("enabled", webhookClient.getEnabled());
                healthInfo.put("healthCheckSuccess", false);
                healthInfo.put("error", response.getErrorMessage());
                healthInfo.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(ApiResponse.error(503, "健康检查失败", healthInfo));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error checking health: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("健康检查时发生错误: " + e.getMessage()));
        }
    }
}