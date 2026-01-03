package com.example.webhook.repository;

import com.example.webhook.model.WebhookSimulation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Webhook模拟配置数据访问接口
 */
@Repository
public interface WebhookSimulationRepository extends JpaRepository<WebhookSimulation, String> {
    Optional<WebhookSimulation> findByName(String name);

    Optional<WebhookSimulation> findByPath(String path);
}