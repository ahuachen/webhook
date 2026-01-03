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
 * Webhook模拟配置实体
 */
@Entity
@Table(name = "webhook_simulation")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookSimulation {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String path; // The path where the webhook will be available

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HttpMethod method;

    @Column(length = 10000) // For potentially large response body
    private String responseBody;

    @Column(nullable = false)
    private Integer responseStatus;

    @ElementCollection
    @CollectionTable(name = "webhook_simulation_headers", joinColumns = @JoinColumn(name = "simulation_id"))
    @MapKeyColumn(name = "header_name")
    @Column(name = "header_value")
    private Map<String, String> responseHeaders;

    @Column(name = "timeout")
    private Integer timeout; // Timeout in seconds

    @Column(name = "created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum HttpMethod {
        GET, POST, PUT, PATCH, DELETE
    }
}