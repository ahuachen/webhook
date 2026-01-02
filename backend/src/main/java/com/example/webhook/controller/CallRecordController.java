package com.example.webhook.controller;

import com.example.webhook.dto.ApiResponse;
import com.example.webhook.dto.CallRecordResponse;
import com.example.webhook.service.CallRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Webhook 调用记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/call-records")
@RequiredArgsConstructor
@Tag(name = "CallRecord", description = "Webhook调用记录管理API")
public class CallRecordController {

    private final CallRecordService callRecordService;

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取调用记录")
    public ResponseEntity<ApiResponse<CallRecordResponse>> getCallRecordById(@PathVariable String id) {
        log.info("GET /api/call-records/{} - Getting call record", id);

        try {
            CallRecordResponse response = callRecordService.getCallRecordById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "获取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error getting call record: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取调用记录时发生错误"));
        }
    }

    @GetMapping
    @Operation(summary = "获取所有调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> getAllCallRecords() {
        log.info("GET /api/call-records - Getting all call records");

        try {
            List<CallRecordResponse> responses = callRecordService.getAllCallRecords();
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting all call records: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取调用记录列表时发生错误"));
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取调用记录")
    public ResponseEntity<ApiResponse<Page<CallRecordResponse>>> getCallRecords(
            @Parameter(description = "分页参数") @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/call-records/page - Getting call records with pageable");

        try {
            Page<CallRecordResponse> page = callRecordService.getCallRecords(pageable);
            return ResponseEntity.ok(ApiResponse.success(page, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records page: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("分页获取调用记录时发生错误"));
        }
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "根据客户端ID获取调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> getCallRecordsByClientId(
            @PathVariable String clientId) {
        log.info("GET /api/call-records/client/{} - Getting call records by clientId", clientId);

        try {
            List<CallRecordResponse> responses = callRecordService.getCallRecordsByClientId(clientId);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by clientId: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据客户端ID获取调用记录时发生错误"));
        }
    }

    @GetMapping("/client/{clientId}/page")
    @Operation(summary = "根据客户端ID分页获取调用记录")
    public ResponseEntity<ApiResponse<Page<CallRecordResponse>>> getCallRecordsByClientId(
            @PathVariable String clientId,
            @Parameter(description = "分页参数") @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/call-records/client/{}/page - Getting call records by clientId with pageable", clientId);

        try {
            Page<CallRecordResponse> page = callRecordService.getCallRecordsByClientId(clientId, pageable);
            return ResponseEntity.ok(ApiResponse.success(page, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by clientId with pageable: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据客户端ID分页获取调用记录时发生错误"));
        }
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "根据状态获取调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> getCallRecordsByStatus(
            @PathVariable String status) {
        log.info("GET /api/call-records/status/{} - Getting call records by status", status);

        try {
            List<CallRecordResponse> responses = callRecordService.getCallRecordsByStatus(status);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据状态获取调用记录时发生错误"));
        }
    }

    @GetMapping("/status/{status}/page")
    @Operation(summary = "根据状态分页获取调用记录")
    public ResponseEntity<ApiResponse<Page<CallRecordResponse>>> getCallRecordsByStatus(
            @PathVariable String status,
            @Parameter(description = "分页参数") @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/call-records/status/{}/page - Getting call records by status with pageable", status);

        try {
            Page<CallRecordResponse> page = callRecordService.getCallRecordsByStatus(status, pageable);
            return ResponseEntity.ok(ApiResponse.success(page, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by status with pageable: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据状态分页获取调用记录时发生错误"));
        }
    }

    @GetMapping("/call-type/{callType}")
    @Operation(summary = "根据调用类型获取调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> getCallRecordsByCallType(
            @PathVariable String callType) {
        log.info("GET /api/call-records/call-type/{} - Getting call records by callType", callType);

        try {
            List<CallRecordResponse> responses = callRecordService.getCallRecordsByCallType(callType);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by callType: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据调用类型获取调用记录时发生错误"));
        }
    }

    @GetMapping("/call-type/{callType}/page")
    @Operation(summary = "根据调用类型分页获取调用记录")
    public ResponseEntity<ApiResponse<Page<CallRecordResponse>>> getCallRecordsByCallType(
            @PathVariable String callType,
            @Parameter(description = "分页参数") @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/call-records/call-type/{}/page - Getting call records by callType with pageable", callType);

        try {
            Page<CallRecordResponse> page = callRecordService.getCallRecordsByCallType(callType, pageable);
            return ResponseEntity.ok(ApiResponse.success(page, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by callType with pageable: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据调用类型分页获取调用记录时发生错误"));
        }
    }

    @GetMapping("/time-range")
    @Operation(summary = "根据创建时间范围获取调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> getCallRecordsByCreatedAtBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        log.info("GET /api/call-records/time-range?start={}&end={} - Getting call records by time range", start, end);

        try {
            List<CallRecordResponse> responses = callRecordService.getCallRecordsByCreatedAtBetween(start, end);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting call records by time range: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("根据时间范围获取调用记录时发生错误"));
        }
    }

    @GetMapping("/search")
    @Operation(summary = "根据关键词搜索调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> searchCallRecordsByKeyword(
            @RequestParam String keyword) {
        log.info("GET /api/call-records/search?keyword={} - Searching call records by keyword", keyword);

        try {
            List<CallRecordResponse> responses = callRecordService.searchCallRecordsByKeyword(keyword);
            return ResponseEntity.ok(ApiResponse.success(responses, "搜索成功"));
        } catch (Exception e) {
            log.error("Error searching call records by keyword: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("搜索调用记录时发生错误"));
        }
    }

    @GetMapping("/recent")
    @Operation(summary = "获取最近N条调用记录")
    public ResponseEntity<ApiResponse<List<CallRecordResponse>>> getRecentCallRecords(
            @RequestParam(defaultValue = "10") int limit) {
        log.info("GET /api/call-records/recent?limit={} - Getting recent call records", limit);

        try {
            List<CallRecordResponse> responses = callRecordService.getRecentCallRecords(limit);
            return ResponseEntity.ok(ApiResponse.success(responses, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting recent call records: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取最近调用记录时发生错误"));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除调用记录")
    public ResponseEntity<ApiResponse<Void>> deleteCallRecord(@PathVariable String id) {
        log.info("DELETE /api/call-records/{} - Deleting call record", id);

        try {
            callRecordService.deleteCallRecord(id);
            return ResponseEntity.ok(ApiResponse.success("调用记录删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting call record: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("删除调用记录时发生错误"));
        }
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除调用记录")
    public ResponseEntity<ApiResponse<Void>> deleteCallRecords(@RequestBody List<String> ids) {
        log.info("DELETE /api/call-records/batch - Deleting call records: {}", ids);

        try {
            callRecordService.deleteCallRecords(ids);
            return ResponseEntity.ok(ApiResponse.success("批量删除成功"));
        } catch (Exception e) {
            log.error("Error deleting call records batch: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("批量删除调用记录时发生错误"));
        }
    }

    @GetMapping("/count")
    @Operation(summary = "统计调用记录数量")
    public ResponseEntity<ApiResponse<Map<String, Object>>> countCallRecords() {
        log.info("GET /api/call-records/count - Counting call records");

        try {
            Map<String, Object> summary = callRecordService.getCallRecordSummary();
            return ResponseEntity.ok(ApiResponse.success(summary, "统计成功"));
        } catch (Exception e) {
            log.error("Error counting call records: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("统计调用记录时发生错误"));
        }
    }

    @GetMapping("/client/{clientId}/count")
    @Operation(summary = "统计指定客户端的调用记录数量")
    public ResponseEntity<ApiResponse<Map<String, Object>>> countCallRecordsByClientId(@PathVariable String clientId) {
        log.info("GET /api/call-records/client/{}/count - Counting call records by clientId", clientId);

        try {
            Map<String, Object> summary = callRecordService.getCallRecordSummaryByClientId(clientId);
            return ResponseEntity.ok(ApiResponse.success(summary, "统计成功"));
        } catch (Exception e) {
            log.error("Error counting call records by clientId: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("统计客户端调用记录时发生错误"));
        }
    }

    @GetMapping("/statistics/daily")
    @Operation(summary = "获取每日调用统计")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDailyCallStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("GET /api/call-records/statistics/daily?startDate={}&endDate={} - Getting daily call statistics",
                startDate, endDate);

        try {
            List<Map<String, Object>> statistics = callRecordService.getDailyCallStatistics(startDate, endDate);
            return ResponseEntity.ok(ApiResponse.success(statistics, "获取成功"));
        } catch (Exception e) {
            log.error("Error getting daily call statistics: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取每日调用统计时发生错误"));
        }
    }

    @PostMapping("/{id}/retry")
    @Operation(summary = "重试失败的调用")
    public ResponseEntity<ApiResponse<CallRecordResponse>> retryCall(@PathVariable String id) {
        log.info("POST /api/call-records/{}/retry - Retrying call record", id);

        try {
            CallRecordResponse response = callRecordService.retryCall(id);
            return ResponseEntity.ok(ApiResponse.success(response, "重试成功"));
        } catch (Exception e) {
            log.error("Error retrying call record: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("重试调用时发生错误: " + e.getMessage()));
        }
    }

    @PostMapping("/export")
    @Operation(summary = "导出调用记录")
    public ResponseEntity<ApiResponse<String>> exportCallRecords(@RequestBody List<String> ids) {
        log.info("POST /api/call-records/export - Exporting call records: {}", ids);

        try {
            String exportData = callRecordService.exportCallRecords(ids);
            return ResponseEntity.ok(ApiResponse.success(exportData, "导出成功"));
        } catch (Exception e) {
            log.error("Error exporting call records: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("导出调用记录时发生错误"));
        }
    }
}