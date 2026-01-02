package com.example.webhook.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 */
@RestController
@RequestMapping("/api/health")
@Tag(name = "健康检查", description = "应用健康状态检查接口")
public class HealthCheckController {

    @GetMapping
    @Operation(summary = "检查应用健康状态", description = "返回应用基本状态信息")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("service", "Webhook Backend");
        healthInfo.put("version", "1.0.0");
        healthInfo.put("environment", System.getProperty("spring.profiles.active", "default"));

        return ResponseEntity.ok(healthInfo);
    }

    @GetMapping("/ping")
    @Operation(summary = "简单ping测试", description = "用于负载均衡器或监控系统检查服务是否可用")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }
}