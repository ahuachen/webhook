package com.example.webhook.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Webhook 调用记录实体
 */
@Entity
@Table(name = "call_record")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class CallRecord {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_call_record_client"))
    private WebhookClient client;

    @Column(name = "client_name", length = 100, nullable = false)
    private String clientName;

    @Column(name = "client_enabled", nullable = false)
    private Boolean clientEnabled;

    @Column(name = "method", length = 10, nullable = false)
    private String method; // HTTP方法

    @Column(name = "url", length = 500, nullable = false)
    private String url;

    @Column(name = "call_type", length = 10, nullable = false)
    private String callType; // 调用类型：sync/async

    @Column(name = "status", length = 20, nullable = false)
    private String status; // 状态：success/failure/pending/timeout

    @Column(name = "status_code")
    private Integer statusCode; // HTTP状态码

    @Column(name = "duration")
    private Integer duration; // 调用耗时，单位：毫秒

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "request_headers", columnDefinition = "TEXT")
    private String requestHeaders; // JSON格式的请求头

    @Column(name = "request_params", columnDefinition = "TEXT")
    private String requestParams; // JSON格式的请求参数

    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody; // 请求体

    @Column(name = "response_headers", columnDefinition = "TEXT")
    private String responseHeaders; // JSON格式的响应头

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody; // 响应体

    @Column(name = "parsed_data", columnDefinition = "TEXT")
    private String parsedData; // JSON格式的解析数据

    @Column(name = "context_variables", columnDefinition = "TEXT")
    private String contextVariables; // JSON格式的上下文变量

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage; // 错误信息

    @Column(name = "execution_logs", columnDefinition = "TEXT")
    private String executionLogs; // JSON格式的执行日志

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 业务方法：检查调用是否成功
    public boolean isSuccessful() {
        return "success".equals(status);
    }

    // 业务方法：检查调用是否完成
    public boolean isCompleted() {
        return "success".equals(status) || "failure".equals(status) || "timeout".equals(status);
    }

    // 业务方法：检查调用是否待处理
    public boolean isPending() {
        return "pending".equals(status);
    }

    // 业务方法：获取调用摘要
    public String getCallSummary() {
        return String.format("CallRecord[client=%s, status=%s, duration=%dms, statusCode=%d]",
                clientName, status, duration != null ? duration : 0, statusCode != null ? statusCode : 0);
    }

    // 业务方法：获取执行时间（毫秒）
    public Long getExecutionTimeInMillis() {
        if (duration != null) {
            return duration.longValue();
        }
        return null;
    }

    // 业务方法：检查是否超时
    public boolean isTimeout() {
        return "timeout".equals(status);
    }

    // 业务方法：检查是否可重试
    public boolean canRetry() {
        return "failure".equals(status) && retryCount != null && retryCount < 10; // 最大重试次数限制
    }
}