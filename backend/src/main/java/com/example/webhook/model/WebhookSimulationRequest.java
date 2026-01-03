package com.example.webhook.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 接收到的Webhook请求数据实体
 */
@Entity
@Table(name = "webhook_simulation_request")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookSimulationRequest {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "simulation_id", nullable = false)
    private String simulationId; // Reference to the webhook simulation config

    @Column(name = "request_method", nullable = false)
    private String requestMethod;

    @Column(name = "request_url", length = 2000)
    private String requestUrl;

    @ElementCollection
    @CollectionTable(name = "webhook_simulation_request_headers", joinColumns = @JoinColumn(name = "request_id"))
    @MapKeyColumn(name = "header_name")
    @Column(name = "header_value")
    private Map<String, String> requestHeaders;

    @Column(name = "request_query_params", length = 5000)
    private String requestQueryParams;

    @Column(name = "request_body", length = 10000)
    private String requestBody;

    @Column(name = "response_status")
    private Integer responseStatus;

    @ElementCollection
    @CollectionTable(name = "webhook_simulation_response_headers", joinColumns = @JoinColumn(name = "request_id"))
    @MapKeyColumn(name = "header_name")
    @Column(name = "header_value")
    private Map<String, String> responseHeaders;

    @Column(name = "response_body", length = 10000)
    private String responseBody;

    @Column(name = "received_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receivedAt;

    @PrePersist
    protected void onCreate() {
        receivedAt = LocalDateTime.now();
    }
}