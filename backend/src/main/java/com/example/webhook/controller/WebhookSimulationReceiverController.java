package com.example.webhook.controller;

import com.example.webhook.dto.WebhookSimulationRequestResponse;
import com.example.webhook.model.WebhookSimulation;
import com.example.webhook.model.WebhookSimulationRequest;
import com.example.webhook.service.WebhookSimulationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Webhook模拟接收控制器 - 处理所有模拟的webhook请求
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class WebhookSimulationReceiverController {

    private final WebhookSimulationService webhookSimulationService;

    // Dynamic endpoints for all HTTP methods
    @RequestMapping(value = "/webhook-sim/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE})
    public ResponseEntity<String> handleWebhookRequest(HttpServletRequest request) {
        log.info("Received webhook simulation request: {} {}", request.getMethod(), request.getRequestURI());

        try {
            // Extract the path after /webhook-sim/
            String requestURI = request.getRequestURI();
            String path = requestURI.replaceFirst("/webhook-sim", "");

            // Find the webhook simulation configuration by path
            com.example.webhook.dto.WebhookSimulationResponse simulation;
            try {
                simulation = webhookSimulationService.getByPath(path);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Webhook simulation configuration not found for path: " + path);
            }

            // Build response based on the simulation configuration
            HttpHeaders headers = new HttpHeaders();
            if (simulation.getResponseHeaders() != null) {
                simulation.getResponseHeaders().forEach(headers::add);
            }

            String responseBody = simulation.getResponseBody() != null ? simulation.getResponseBody() : "";
            int responseStatus = simulation.getResponseStatus() != null ? simulation.getResponseStatus() : 200;

            // Save the received request with response information
            WebhookSimulationRequest receivedRequest = saveReceivedRequest(
                request,
                simulation.getId(),
                responseStatus,
                simulation.getResponseHeaders(),
                responseBody
            );

            return ResponseEntity.status(responseStatus)
                    .headers(headers)
                    .body(responseBody);

        } catch (Exception e) {
            log.error("Error processing webhook simulation request: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook simulation request");
        }
    }

    private WebhookSimulationRequest saveReceivedRequest(
        HttpServletRequest request,
        String simulationId,
        int responseStatus,
        Map<String, String> responseHeaders,
        String responseBody
    ) {
        // Extract request headers
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        if (headerNames != null) {
            while (headerNames.hasMoreElements()) {
                String name = headerNames.nextElement();
                headers.put(name, request.getHeader(name));
            }
        }

        // Extract query parameters
        Map<String, String[]> parameterMap = request.getParameterMap();
        String queryParams = parameterMap.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + String.join(",", entry.getValue()))
                .collect(Collectors.joining("&"));

        // Get request body (reading from input stream requires careful handling)
        String body = getRequestBody(request);

        WebhookSimulationRequest receivedRequest = WebhookSimulationRequest.builder()
                .simulationId(simulationId)
                .requestMethod(request.getMethod())
                .requestUrl(request.getRequestURL().toString())
                .requestHeaders(headers)
                .requestQueryParams(queryParams)
                .requestBody(body)
                .responseStatus(responseStatus)
                .responseHeaders(responseHeaders)
                .responseBody(responseBody)
                .receivedAt(LocalDateTime.now())
                .build();

        log.info("Saving request with response - status: {}, body: {}, headers: {}", responseStatus, responseBody, responseHeaders);
        WebhookSimulationRequest saved = webhookSimulationService.saveReceivedRequest(receivedRequest);
        log.info("Saved request - responseStatus: {}, responseBody: {}", saved.getResponseStatus(), saved.getResponseBody());
        return saved;
    }

    private String getRequestBody(HttpServletRequest request) {
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        } catch (IOException e) {
            log.debug("Could not read request body: {}", e.getMessage());
        }
        return body.toString();
    }
}