package com.example.webhook.service;

import com.example.webhook.dto.*;
import com.example.webhook.model.WebhookSimulation;
import com.example.webhook.model.WebhookSimulationRequest;
import com.example.webhook.repository.WebhookSimulationRepository;
import com.example.webhook.repository.WebhookSimulationRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Webhook模拟服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class WebhookSimulationService {

    private final WebhookSimulationRepository webhookSimulationRepository;
    private final WebhookSimulationRequestRepository webhookSimulationRequestRepository;

    @Transactional(readOnly = true)
    public List<WebhookSimulationResponse> getAllSimulations() {
        return webhookSimulationRepository.findAll()
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WebhookSimulationResponse getById(String id) {
        WebhookSimulation simulation = webhookSimulationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook模拟配置不存在: " + id));
        return toResponseDto(simulation);
    }

    public WebhookSimulationResponse createSimulation(WebhookSimulationCreateRequest request) {
        // 检查路径是否已存在
        if (webhookSimulationRepository.findByPath(request.getPath()).isPresent()) {
            throw new IllegalArgumentException("路径已存在: " + request.getPath());
        }

        WebhookSimulation simulation = WebhookSimulation.builder()
                .id(generateId()) // Generate new ID
                .name(request.getName())
                .path(request.getPath())
                .method(request.getMethod())
                .responseBody(request.getResponseBody())
                .responseStatus(request.getResponseStatus())
                .responseHeaders(request.getResponseHeaders())
                .build();

        simulation = webhookSimulationRepository.save(simulation);
        return toResponseDto(simulation);
    }

    public WebhookSimulationResponse updateSimulation(String id, WebhookSimulationUpdateRequest request) {
        WebhookSimulation simulation = webhookSimulationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook模拟配置不存在: " + id));

        // 检查路径是否被其他配置使用
        if (!simulation.getPath().equals(request.getPath())) {
            if (webhookSimulationRepository.findByPath(request.getPath()).isPresent()) {
                throw new IllegalArgumentException("路径已存在: " + request.getPath());
            }
        }

        simulation.setName(request.getName());
        simulation.setPath(request.getPath());
        simulation.setMethod(request.getMethod());
        simulation.setResponseBody(request.getResponseBody());
        simulation.setResponseStatus(request.getResponseStatus());
        simulation.setResponseHeaders(request.getResponseHeaders());

        simulation = webhookSimulationRepository.save(simulation);
        return toResponseDto(simulation);
    }

    public void deleteSimulation(String id) {
        if (!webhookSimulationRepository.existsById(id)) {
            throw new IllegalArgumentException("Webhook模拟配置不存在: " + id);
        }
        webhookSimulationRepository.deleteById(id);
    }

    public WebhookSimulationResponse getByPath(String path) {
        WebhookSimulation simulation = webhookSimulationRepository.findByPath(path)
                .orElseThrow(() -> new IllegalArgumentException("Webhook模拟配置不存在: " + path));
        return toResponseDto(simulation);
    }

    public WebhookSimulationRequest saveReceivedRequest(WebhookSimulationRequest request) {
        // Set ID if not already set
        if (request.getId() == null) {
            request = WebhookSimulationRequest.builder()
                    .id(generateId())
                    .simulationId(request.getSimulationId())
                    .requestMethod(request.getRequestMethod())
                    .requestUrl(request.getRequestUrl())
                    .requestHeaders(request.getRequestHeaders())
                    .requestQueryParams(request.getRequestQueryParams())
                    .requestBody(request.getRequestBody())
                    .responseStatus(request.getResponseStatus())
                    .responseHeaders(request.getResponseHeaders())
                    .responseBody(request.getResponseBody())
                    .receivedAt(request.getReceivedAt())
                    .build();
        }
        return webhookSimulationRequestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<WebhookSimulationRequestResponse> getReceivedRequests(String simulationId) {
        List<WebhookSimulationRequest> requests = webhookSimulationRequestRepository.findBySimulationId(simulationId);
        return requests.stream()
                .map(this::toRequestResponseDto)
                .collect(Collectors.toList());
    }

    private WebhookSimulationResponse toResponseDto(WebhookSimulation simulation) {
        return WebhookSimulationResponse.builder()
                .id(simulation.getId())
                .name(simulation.getName())
                .path(simulation.getPath())
                .method(simulation.getMethod())
                .responseBody(simulation.getResponseBody())
                .responseStatus(simulation.getResponseStatus())
                .responseHeaders(simulation.getResponseHeaders())
                .createdAt(simulation.getCreatedAt())
                .updatedAt(simulation.getUpdatedAt())
                .build();
    }

    private WebhookSimulationRequestResponse toRequestResponseDto(WebhookSimulationRequest request) {
        return WebhookSimulationRequestResponse.builder()
                .id(request.getId())
                .simulationId(request.getSimulationId())
                .requestMethod(request.getRequestMethod())
                .requestUrl(request.getRequestUrl())
                .requestHeaders(request.getRequestHeaders())
                .requestQueryParams(request.getRequestQueryParams())
                .requestBody(request.getRequestBody())
                .responseStatus(request.getResponseStatus())
                .responseHeaders(request.getResponseHeaders())
                .responseBody(request.getResponseBody())
                .receivedAt(request.getReceivedAt())
                .build();
    }

    private String generateId() {
        // Generate a UUID without dashes to keep it short
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}