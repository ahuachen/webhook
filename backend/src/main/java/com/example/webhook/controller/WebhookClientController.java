package com.example.webhook.controller;

import com.example.webhook.dto.*;
import com.example.webhook.service.WebhookClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Webhook 客户端配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/webhook-clients")
@RequiredArgsConstructor
@Tag(name = "WebhookClient", description = "Webhook客户端配置管理API")
@Validated
public class WebhookClientController {

    private final WebhookClientService webhookClientService;

    @PostMapping
    @Operation(summary = "创建Webhook客户端配置")
    public ResponseEntity<ApiResponse<WebhookClientResponse>> createWebhookClient(
            @Valid @RequestBody WebhookClientCreateRequest request) {
        log.info("POST /api/webhook-clients - Creating webhook client: {}", request.getName());

        try {
            WebhookClientResponse response = webhookClientService.createWebhookClient(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(response, "Webhook客户端创建成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("创建Webhook客户端时发生错误"));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新Webhook客户端配置")
    public ResponseEntity<ApiResponse<WebhookClientResponse>> updateWebhookClient(
            @PathVariable String id,
            @Valid @RequestBody WebhookClientUpdateRequest request) {
        log.info("PUT /api/webhook-clients/{} - Updating webhook client", id);

        try {
            WebhookClientResponse response = webhookClientService.updateWebhookClient(id, request);
            return ResponseEntity.ok(ApiResponse.success(response, "Webhook客户端更新成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("更新Webhook客户端时发生错误"));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除Webhook客户端配置")
    public ResponseEntity<ApiResponse<Void>> deleteWebhookClient(@PathVariable String id) {
        log.info("DELETE /api/webhook-clients/{} - Deleting webhook client", id);

        try {
            webhookClientService.deleteWebhookClient(id);
            return ResponseEntity.ok(ApiResponse.success("Webhook客户端删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("删除Webhook客户端时发生错误"));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取Webhook客户端配置")
    public ResponseEntity<ApiResponse<WebhookClientResponse>> getWebhookClientById(@PathVariable String id) {
        log.info("GET /api/webhook-clients/{} - Getting webhook client", id);

        try {
            WebhookClientResponse response = webhookClientService.getWebhookClientById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "获取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error getting webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取Webhook客户端时发生错误"));
        }
    }

    @GetMapping
    @Operation(summary = "获取所有Webhook客户端配置")
    public ResponseEntity<ApiResponse<List<WebhookClientResponse>>> getAllWebhookClients() {
        log.info("GET /api/webhook-clients - Getting all webhook clients");

        try {
            List<WebhookClientResponse> responses = webhookClientService.getAllWebhookClients();
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting all webhook clients: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取Webhook客户端列表时发生错误"));
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取Webhook客户端配置")
    public ResponseEntity<ApiResponse<Page<WebhookClientResponse>>> getWebhookClients(
            @Parameter(description = "分页参数") @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/webhook-clients/page - Getting webhook clients with pageable");

        try {
            Page<WebhookClientResponse> page = webhookClientService.getWebhookClients(pageable);
            return ResponseEntity.ok(ApiResponse.success(page, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting webhook clients page: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("分页获取Webhook客户端时发生错误"));
        }
    }

    @GetMapping("/search")
    @Operation(summary = "根据名称搜索Webhook客户端配置")
    public ResponseEntity<ApiResponse<List<WebhookClientResponse>>> searchWebhookClientsByName(
            @RequestParam String name) {
        log.info("GET /api/webhook-clients/search?name={} - Searching webhook clients by name", name);

        try {
            List<WebhookClientResponse> responses = webhookClientService.searchWebhookClientsByName(name);
            return ResponseEntity.ok(ApiResponse.success(responses, "搜索成功"));
        } catch (Exception e) {
            log.error("Error searching webhook clients by name: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("搜索Webhook客户端时发生错误"));
        }
    }

    @GetMapping("/enabled/{enabled}")
    @Operation(summary = "根据启用状态获取Webhook客户端配置")
    public ResponseEntity<ApiResponse<List<WebhookClientResponse>>> getWebhookClientsByEnabled(
            @PathVariable Boolean enabled) {
        log.info("GET /api/webhook-clients/enabled/{} - Getting webhook clients by enabled", enabled);

        try {
            List<WebhookClientResponse> responses = webhookClientService.getWebhookClientsByEnabled(enabled);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting webhook clients by enabled: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据启用状态获取Webhook客户端时发生错误"));
        }
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "启用Webhook客户端配置")
    public ResponseEntity<ApiResponse<WebhookClientResponse>> enableWebhookClient(@PathVariable String id) {
        log.info("PUT /api/webhook-clients/{}/enable - Enabling webhook client", id);

        try {
            WebhookClientResponse response = webhookClientService.enableWebhookClient(id);
            return ResponseEntity.ok(ApiResponse.success(response, "Webhook客户端已启用"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error enabling webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("启用Webhook客户端时发生错误"));
        }
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "禁用Webhook客户端配置")
    public ResponseEntity<ApiResponse<WebhookClientResponse>> disableWebhookClient(@PathVariable String id) {
        log.info("PUT /api/webhook-clients/{}/disable - Disabling webhook client", id);

        try {
            WebhookClientResponse response = webhookClientService.disableWebhookClient(id);
            return ResponseEntity.ok(ApiResponse.success(response, "Webhook客户端已禁用"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error disabling webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("禁用Webhook客户端时发生错误"));
        }
    }

    @PostMapping("/{id}/test")
    @Operation(summary = "测试Webhook客户端配置")
    public ResponseEntity<ApiResponse<Object>> testWebhookClient(
            @PathVariable String id,
            @Valid @RequestBody(required = false) CallRequest testRequest) {
        log.info("POST /api/webhook-clients/{}/test - Testing webhook client", id);

        try {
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

            Object result = webhookClientService.testWebhookClient(id, testRequest);
            return ResponseEntity.ok(ApiResponse.success(result, "测试成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error testing webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("测试Webhook客户端时发生错误"));
        }
    }

    @PostMapping("/{id}/duplicate")
    @Operation(summary = "复制Webhook客户端配置")
    public ResponseEntity<ApiResponse<WebhookClientResponse>> duplicateWebhookClient(@PathVariable String id) {
        log.info("POST /api/webhook-clients/{}/duplicate - Duplicating webhook client", id);

        try {
            WebhookClientResponse response = webhookClientService.duplicateWebhookClient(id);
            return ResponseEntity.ok(ApiResponse.success(response, "Webhook客户端复制成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error duplicating webhook client: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("复制Webhook客户端时发生错误"));
        }
    }

    @PostMapping("/export")
    @Operation(summary = "导出Webhook客户端配置")
    public ResponseEntity<ApiResponse<String>> exportWebhookClients(@RequestBody List<String> ids) {
        log.info("POST /api/webhook-clients/export - Exporting webhook clients: {}", ids);

        try {
            String exportData = webhookClientService.exportWebhookClients(ids);
            return ResponseEntity.ok(ApiResponse.success(exportData, "导出成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error exporting webhook clients: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("导出Webhook客户端时发生错误"));
        }
    }

    @PostMapping("/import")
    @Operation(summary = "导入Webhook客户端配置")
    public ResponseEntity<ApiResponse<List<WebhookClientResponse>>> importWebhookClients(
            @RequestBody String importData) {
        log.info("POST /api/webhook-clients/import - Importing webhook clients");

        try {
            List<WebhookClientResponse> responses = webhookClientService.importWebhookClients(importData);
            return ResponseEntity.ok(ApiResponse.success(responses, "导入成功"));
        } catch (Exception e) {
            log.error("Error importing webhook clients: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("导入Webhook客户端时发生错误: " + e.getMessage()));
        }
    }

    @GetMapping("/count")
    @Operation(summary = "统计Webhook客户端配置数量")
    public ResponseEntity<ApiResponse<Object>> countWebhookClients() {
        log.info("GET /api/webhook-clients/count - Counting webhook clients");

        try {
            long total = webhookClientService.countWebhookClients();
            long enabled = webhookClientService.countEnabledWebhookClients();
            long disabled = webhookClientService.countDisabledWebhookClients();

            Map<String, Long> counts = new HashMap<>();
            counts.put("total", total);
            counts.put("enabled", enabled);
            counts.put("disabled", disabled);
            return ResponseEntity.ok(ApiResponse.success(counts, "统计成功"));
        } catch (Exception e) {
            log.error("Error counting webhook clients: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("统计Webhook客户端时发生错误"));
        }
    }

    @GetMapping("/exists")
    @Operation(summary = "检查名称是否已存在")
    public ResponseEntity<ApiResponse<Boolean>> existsByName(@RequestParam String name) {
        log.info("GET /api/webhook-clients/exists?name={} - Checking if name exists", name);

        try {
            boolean exists = webhookClientService.existsByName(name);
            return ResponseEntity.ok(ApiResponse.success(exists, "检查成功"));
        } catch (Exception e) {
            log.error("Error checking if name exists: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("检查名称是否存在时发生错误"));
        }
    }
}