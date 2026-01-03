package com.example.webhook.repository;

import com.example.webhook.model.WebhookSimulationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Webhook模拟接收请求数据访问接口
 */
@Repository
public interface WebhookSimulationRequestRepository extends JpaRepository<WebhookSimulationRequest, String> {
    List<WebhookSimulationRequest> findBySimulationId(String simulationId);
}