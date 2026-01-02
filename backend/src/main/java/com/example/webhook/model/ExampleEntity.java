package com.example.webhook.model;

import javax.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 示例实体类，展示 JPA 实体定义的最佳实践
 */
@Entity
@Table(name = "example_entities")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ExampleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private Integer value;

    @Column(name = "is_active")
    private Boolean active = true;

    @Column(name = "category", length = 50)
    private String category;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version")
    private Long version;

    /**
     * 业务方法示例：验证实体状态
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() && value != null && value >= 0;
    }

    /**
     * 业务方法示例：激活实体
     */
    public void activate() {
        this.active = true;
    }

    /**
     * 业务方法示例：停用实体
     */
    public void deactivate() {
        this.active = false;
    }
}