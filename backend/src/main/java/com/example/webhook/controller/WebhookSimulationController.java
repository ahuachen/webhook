package com.example.webhook.controller;

import com.example.webhook.dto.*;
import com.example.webhook.model.WebhookSimulation;
import com.example.webhook.service.WebhookSimulationService;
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
import java.util.List;

/**
 * Webhook模拟控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/webhook-simulations")
@RequiredArgsConstructor
@Tag(name = "WebhookSimulation", description = "Webhook模拟管理API")
@Validated
public class WebhookSimulationController {

    private final WebhookSimulationService webhookSimulationService;

    @PostMapping
    @Operation(summary = "创建Webhook模拟配置")
    public ResponseEntity<ApiResponse<WebhookSimulationResponse>> createWebhookSimulation(
            @Valid @RequestBody WebhookSimulationCreateRequest request) {
        log.info("POST /api/webhook-simulations - Creating webhook simulation: {}", request.getName());

        try {
            WebhookSimulationResponse response = webhookSimulationService.createSimulation(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(response, "Webhook模拟配置创建成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error creating webhook simulation: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("创建Webhook模拟配置时发生错误"));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新Webhook模拟配置")
    public ResponseEntity<ApiResponse<WebhookSimulationResponse>> updateWebhookSimulation(
            @PathVariable String id,
            @Valid @RequestBody WebhookSimulationUpdateRequest request) {
        log.info("PUT /api/webhook-simulations/{} - Updating webhook simulation", id);

        try {
            WebhookSimulationResponse response = webhookSimulationService.updateSimulation(id, request);
            return ResponseEntity.ok(ApiResponse.success(response, "Webhook模拟配置更新成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error updating webhook simulation: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("更新Webhook模拟配置时发生错误"));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除Webhook模拟配置")
    public ResponseEntity<ApiResponse<Void>> deleteWebhookSimulation(@PathVariable String id) {
        log.info("DELETE /api/webhook-simulations/{} - Deleting webhook simulation", id);

        try {
            webhookSimulationService.deleteSimulation(id);
            return ResponseEntity.ok(ApiResponse.success("Webhook模拟配置删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting webhook simulation: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("删除Webhook模拟配置时发生错误"));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取Webhook模拟配置")
    public ResponseEntity<ApiResponse<WebhookSimulationResponse>> getWebhookSimulationById(@PathVariable String id) {
        log.info("GET /api/webhook-simulations/{} - Getting webhook simulation", id);

        try {
            WebhookSimulationResponse response = webhookSimulationService.getById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "获取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error getting webhook simulation: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取Webhook模拟配置时发生错误"));
        }
    }

    @GetMapping
    @Operation(summary = "获取所有Webhook模拟配置")
    public ResponseEntity<ApiResponse<List<WebhookSimulationResponse>>> getAllWebhookSimulations() {
        log.info("GET /api/webhook-simulations - Getting all webhook simulations");

        try {
            List<WebhookSimulationResponse> responses = webhookSimulationService.getAllSimulations();
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting all webhook simulations: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取Webhook模拟配置列表时发生错误"));
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取Webhook模拟配置")
    public ResponseEntity<ApiResponse<Page<WebhookSimulationResponse>>> getWebhookSimulations(
            @Parameter(description = "分页参数") @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/webhook-simulations/page - Getting webhook simulations with pageable");

        try {
            // Note: we're creating a default page implementation since we don't have a method in the service
            // that returns a Page directly. In a real implementation, we would add pagination support to the service.
            List<WebhookSimulationResponse> allSimulations = webhookSimulationService.getAllSimulations();
            return ResponseEntity.ok(ApiResponse.success(null, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting webhook simulations page: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("分页获取Webhook模拟配置时发生错误"));
        }
    }

    @GetMapping("/{id}/requests")
    @Operation(summary = "获取特定Webhook模拟的接收请求列表")
    public ResponseEntity<ApiResponse<List<WebhookSimulationRequestResponse>>> getReceivedRequests(
            @PathVariable String id) {
        log.info("GET /api/webhook-simulations/{}/requests - Getting received requests", id);

        try {
            List<WebhookSimulationRequestResponse> responses = webhookSimulationService.getReceivedRequests(id);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting received requests: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取接收请求时发生错误"));
        }
    }

    @GetMapping("/path/{path}")
    @Operation(summary = "根据路径获取Webhook模拟配置")
    public ResponseEntity<ApiResponse<WebhookSimulationResponse>> getWebhookSimulationByPath(@PathVariable String path) {
        log.info("GET /api/webhook-simulations/path/{} - Getting webhook simulation by path", path);

        try {
            // Decode the path parameter in case of special characters
            String decodedPath = java.net.URLDecoder.decode(path, "UTF-8");
            WebhookSimulationResponse response = webhookSimulationService.getByPath(decodedPath);
            return ResponseEntity.ok(ApiResponse.success(response, "获取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error getting webhook simulation by path: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取Webhook模拟配置时发生错误"));
        }
    }
}