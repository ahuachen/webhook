package com.ynet.webhook.engine.impl;

import com.ynet.webhook.dto.CallRequest;
import com.ynet.webhook.dto.CallResponse;
import com.ynet.webhook.engine.CallExecutor;
import com.ynet.webhook.engine.JsonPathParser;
import com.ynet.webhook.engine.VariableReplacer;
import com.ynet.webhook.model.CallRecord;
import com.ynet.webhook.model.WebhookClient;
import com.ynet.webhook.repository.CallRecordRepository;
import com.ynet.webhook.service.CallRecordService;
import com.ynet.webhook.util.AuthenticationUtil;
import com.ynet.webhook.util.AuthenticationHandler;
import com.ynet.webhook.config.AuthenticationConfigWrapper;
import com.ynet.webhook.config.SignatureAuthConfig;
import com.ynet.webhook.config.AuthenticationConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 默认Webhook调用执行器实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultCallExecutor implements CallExecutor {

    private final VariableReplacer variableReplacer;
    private final JsonPathParser jsonPathParser;
    private final CallRecordRepository callRecordRepository;
    private final CallRecordService callRecordService;

    private final ExecutorService asyncExecutor = Executors.newCachedThreadPool();

    @Override
    @Transactional
    public CallResponse execute(WebhookClient webhookClient, CallRequest callRequest) {
        log.info("Executing webhook call for client: {}", webhookClient.getName());

        // 检查客户端是否启用
        if (Boolean.FALSE.equals(webhookClient.getEnabled())) {
            return CallResponse.failure(null, "Webhook客户端已禁用", null, null, false);
        }

        // 确定调用类型：同步还是异步
        boolean shouldExecuteAsync = Boolean.TRUE.equals(webhookClient.getEnableAsync()) &&
                !Boolean.TRUE.equals(callRequest.getForceSync());

        if (shouldExecuteAsync) {
            return executeAsync(webhookClient, callRequest);
        } else {
            return executeSync(webhookClient, callRequest);
        }
    }

    @Override
    @Transactional
    public CallResponse executeSync(WebhookClient webhookClient, CallRequest callRequest) {
        log.info("Executing sync webhook call for client: {}", webhookClient.getName());

        // 创建调用记录
        CallRecord callRecord = createCallRecord(webhookClient, callRequest, "sync");

        // 初始化执行日志
        List<Map<String, Object>> executionLogs = new ArrayList<>();

        try {
            // 添加开始执行日志
            Map<String, Object> startLogDetails = new HashMap<>();
            startLogDetails.put("clientId", webhookClient.getId());
            startLogDetails.put("clientName", webhookClient.getName());
            startLogDetails.put("method", webhookClient.getMethod());
            startLogDetails.put("url", webhookClient.getUrl());
            addExecutionLog(executionLogs, "INFO", "开始执行同步Webhook调用", startLogDetails);

            // 准备请求数据
            Map<String, Object> context = callRequest.getContext() != null ? callRequest.getContext() : new HashMap<>();
            log.debug("Context map: {}", context);
            Map<String, String> requestHeaders = prepareRequestHeaders(webhookClient, callRequest, context);
            Map<String, String> requestParams = prepareRequestParams(webhookClient, callRequest, context);
            String requestBody = prepareRequestBody(webhookClient, callRequest, context);
            String url = prepareUrl(webhookClient, callRequest, context);

            // 应用认证配置（在body准备之后）
            // 注意：认证配置的解析和应用必须在请求体准备之后，因为签名可能需要使用请求体内容
            try {
                log.debug("Parsing authentication configuration for client: {}", webhookClient.getName());
                AuthenticationConfigWrapper authConfig = AuthenticationHandler.parseConfig(
                    webhookClient.getAuthenticationConfig()
                );

                if (authConfig != null && authConfig.getEnabled()) {
                    log.info("Applying authentication type: {}", authConfig.getClass().getSimpleName());
                    requestHeaders = AuthenticationHandler.applyAuthentication(authConfig, requestHeaders);
                }

                // 如果是签名认证，使用支持body签名的方法
                if (authConfig instanceof SignatureAuthConfig) {
                    SignatureAuthConfig sigConfig = (SignatureAuthConfig) authConfig;
                    log.info("Applying signature authentication with algorithm: {}", sigConfig.getAlgorithm());
                    log.debug("Signature position: {}, Signature key: {}", sigConfig.getSignaturePosition(), sigConfig.getSignatureKey());

                    AuthenticationUtil.AuthenticationResult authResult = AuthenticationUtil.applyAuthentication(
                            convertToLegacyConfig(sigConfig),
                            requestHeaders,
                            requestParams,
                            requestBody,
                            context
                    );
                    requestHeaders = authResult.getHeaders();
                    requestParams = authResult.getParams();

                    // 记录生成的签名（如果有）
                    if (sigConfig.getSignaturePosition().equals("header") && requestHeaders.containsKey(sigConfig.getSignatureKey())) {
                        log.debug("Generated signature header: {} = {}", sigConfig.getSignatureKey(),
                                requestHeaders.get(sigConfig.getSignatureKey()).substring(0, Math.min(20, requestHeaders.get(sigConfig.getSignatureKey()).length())) + "...");
                    }
                }
            } catch (Exception e) {
                log.error("Failed to apply authentication for client: {} - Error: {}", webhookClient.getName(), e.getMessage(), e);
                // 继续执行，但不使用认证
            }

            // 保存请求参数到调用记录
            String requestHeadersJson = mapToJson(requestHeaders);
            String requestParamsJson = mapToJson(requestParams);
            String contextVariablesJson = mapToJson(context);
            log.debug("Request headers JSON: {}", requestHeadersJson);
            log.debug("Request params JSON: {}", requestParamsJson);
            log.debug("Context variables JSON: {}", contextVariablesJson);

            callRecord.setRequestHeaders(requestHeadersJson);
            callRecord.setRequestParams(requestParamsJson);
            callRecord.setRequestBody(requestBody);
            callRecord.setContextVariables(contextVariablesJson);
            callRecordRepository.save(callRecord);

            // 添加HTTP调用开始日志
            Map<String, Object> httpCallStartDetails = new HashMap<>();
            httpCallStartDetails.put("url", url);
            httpCallStartDetails.put("method", webhookClient.getMethod());
            httpCallStartDetails.put("timeout", webhookClient.getTimeout());
            httpCallStartDetails.put("hasRequestBody", requestBody != null && !requestBody.isEmpty());
            httpCallStartDetails.put("requestHeadersCount", requestHeaders != null ? requestHeaders.size() : 0);
            addExecutionLog(executionLogs, "INFO", "开始执行HTTP调用", httpCallStartDetails);

            // 执行HTTP调用
            log.debug("Executing HTTP call to: {} with method: {}", url, webhookClient.getMethod());
            HttpClientResult httpResult = executeHttpCall(
                    webhookClient.getMethod(),
                    url,
                    requestHeaders,
                    requestParams,
                    requestBody,
                    webhookClient.getTimeout(),
                    callRequest.getTimeout()
            );

            // 添加HTTP调用结果日志
            Map<String, Object> httpCallResultDetails = new HashMap<>();
            httpCallResultDetails.put("success", httpResult.isSuccess());
            httpCallResultDetails.put("statusCode", httpResult.getStatusCode());
            httpCallResultDetails.put("duration", httpResult.getDuration());
            httpCallResultDetails.put("hasResponseBody", httpResult.getResponseBody() != null && !httpResult.getResponseBody().isEmpty());
            httpCallResultDetails.put("responseHeadersCount", httpResult.getResponseHeaders() != null ? httpResult.getResponseHeaders().size() : 0);

            if (!httpResult.isSuccess()) {
                httpCallResultDetails.put("errorMessage", httpResult.getErrorMessage());
            }

            String logLevel = httpResult.isSuccess() ? "INFO" : "ERROR";
            String logMessage = httpResult.isSuccess() ? "HTTP调用成功" : "HTTP调用失败";

            addExecutionLog(executionLogs, logLevel, logMessage, httpCallResultDetails);

            // 记录响应头（仅debug级别）
            if (log.isDebugEnabled() && httpResult.getResponseHeaders() != null && !httpResult.getResponseHeaders().isEmpty()) {
                log.debug("Response headers: {}", httpResult.getResponseHeaders());
            }

            // 解析响应数据
            Map<String, Object> parsedData = null;
            if (Boolean.TRUE.equals(webhookClient.getEnableParsing()) && httpResult.isSuccess()) {
                try {
                    parsedData = jsonPathParser.parseResponseFromCreateRequest(httpResult.getResponseBody(),
                            webhookClient.getParsingRules() != null ? parseParsingRules(webhookClient.getParsingRules()) : Collections.emptyList());
                } catch (Exception e) {
                    log.warn("Failed to parse response data: {}", e.getMessage());
                    // 添加解析失败日志
                    Map<String, Object> parseErrorDetails = new HashMap<>();
                    parseErrorDetails.put("error", e.getMessage());
                    addExecutionLog(executionLogs, "ERROR", "解析响应数据失败", parseErrorDetails);
                }
            }

            // 添加解析结果日志
            if (parsedData != null) {
                Map<String, Object> parseResultDetails = new HashMap<>();
                parseResultDetails.put("parsedFieldsCount", parsedData.size());
                parseResultDetails.put("parsedFields", parsedData.keySet());
                addExecutionLog(executionLogs, "INFO", "成功解析响应数据", parseResultDetails);
            }

            // 更新调用记录（包含解析数据）
            updateCallRecordWithResult(callRecord, httpResult, parsedData, executionLogs);

            // 保存调用记录
            callRecordRepository.save(callRecord);

            // 构建响应
            if (httpResult.isSuccess()) {
                return CallResponse.success(
                        callRecord.getId(),
                        httpResult.getStatusCode(),
                        httpResult.getDuration(),
                        parsedData != null ? parsedData : Collections.singletonMap("raw", httpResult.getResponseBody()),
                        httpResult.getResponseBody(),
                        httpResult.getResponseHeaders(),
                        callRecord.getRequestHeaders() != null ? parseJsonToMap(callRecord.getRequestHeaders()) : Collections.emptyMap(),
                        callRecord.getRequestBody(),
                        callRequest.getTraceId(),
                        "sync",
                        false
                );
            } else {
                return CallResponse.failure(
                        callRecord.getId(),
                        httpResult.getErrorMessage(),
                        Collections.singletonMap("statusCode", httpResult.getStatusCode()),
                        callRequest.getTraceId(),
                        "sync",
                        false
                );
            }
        } catch (Exception e) {
            log.error("Error executing sync webhook call: {}", e.getMessage(), e);

            // 添加异常错误日志
            Map<String, Object> errorDetails = new HashMap<>();
            errorDetails.put("error", e.getMessage());
            errorDetails.put("errorType", e.getClass().getName());
            addExecutionLog(executionLogs, "ERROR", "执行Webhook调用时发生异常", errorDetails);

            // 更新调用记录为失败状态
            callRecord.setStatus("failure");
            callRecord.setErrorMessage(e.getMessage());

            // 保存执行日志
            if (executionLogs != null && !executionLogs.isEmpty()) {
                callRecord.setExecutionLogs(listToJson(executionLogs));
            }

            callRecord.setUpdatedAt(LocalDateTime.now());
            callRecordRepository.save(callRecord);

            return CallResponse.failure(
                    callRecord.getId(),
                    "调用执行失败: " + e.getMessage(),
                    callRequest.getTraceId(),
                    "sync",
                    false
            );
        }
    }

    @Override
    @Transactional
    public CallResponse executeAsync(WebhookClient webhookClient, CallRequest callRequest) {
        log.info("Executing async webhook call for client: {}", webhookClient.getName());

        // 创建调用记录（初始状态为pending）
        CallRecord callRecord = createCallRecord(webhookClient, callRequest, "async");
        callRecord.setStatus("pending");
        callRecordRepository.save(callRecord);

        // 异步执行调用
        CompletableFuture.runAsync(() -> {
            try {
                executeSync(webhookClient, callRequest);
            } catch (Exception e) {
                log.error("Error in async webhook call execution: {}", e.getMessage(), e);
            }
        }, asyncExecutor);

        return CallResponse.async(callRecord.getId(), callRequest.getTraceId());
    }

    @Override
    @Transactional(readOnly = true)
    public CallResponse getAsyncResult(String callRecordId) {
        log.debug("Getting async result for callRecordId: {}", callRecordId);

        CallRecord callRecord = callRecordRepository.findById(callRecordId)
                .orElseThrow(() -> new IllegalArgumentException("调用记录不存在: " + callRecordId));

        if ("pending".equals(callRecord.getStatus())) {
            return CallResponse.async(callRecordId, null);
        }

        // 构建响应
        if ("success".equals(callRecord.getStatus())) {
            Map<String, Object> parsedData = null;
            if (callRecord.getParsedData() != null) {
                // TODO: 从parsedData字段解析数据
            }

            return CallResponse.success(
                    callRecordId,
                    callRecord.getStatusCode(),
                    callRecord.getDuration(),
                    parsedData != null ? parsedData : Collections.singletonMap("raw", callRecord.getResponseBody()),
                    null,
                    "async",
                    true
            );
        } else {
            return CallResponse.failure(
                    callRecordId,
                    callRecord.getErrorMessage(),
                    null,
                    "async",
                    true
            );
        }
    }

    @Override
    @Transactional
    public CallResponse retryCall(String callRecordId) {
        log.info("Retrying call record with id: {}", callRecordId);

        CallRecord callRecord = callRecordRepository.findById(callRecordId)
                .orElseThrow(() -> new IllegalArgumentException("调用记录不存在: " + callRecordId));

        // TODO: 实现重试逻辑，需要获取原始请求数据并重新执行
        throw new UnsupportedOperationException("重试功能待实现");
    }

    @Override
    @Transactional
    public boolean cancelAsyncCall(String callRecordId) {
        log.info("Cancelling async call with id: {}", callRecordId);

        CallRecord callRecord = callRecordRepository.findById(callRecordId)
                .orElseThrow(() -> new IllegalArgumentException("调用记录不存在: " + callRecordId));

        if (!"pending".equals(callRecord.getStatus())) {
            log.warn("Cannot cancel call record with status: {}", callRecord.getStatus());
            return false;
        }

        // 更新状态为取消
        callRecord.setStatus("cancelled");
        callRecord.setUpdatedAt(LocalDateTime.now());
        callRecordRepository.save(callRecord);

        log.info("Async call cancelled: {}", callRecordId);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public ValidationResult validateClient(WebhookClient webhookClient) {
        log.debug("Validating webhook client: {}", webhookClient.getId());

        List<String> errors = new ArrayList<>();

        // 验证基本字段
        if (webhookClient.getName() == null || webhookClient.getName().trim().isEmpty()) {
            errors.add("客户端名称不能为空");
        }

        if (webhookClient.getMethod() == null || webhookClient.getMethod().trim().isEmpty()) {
            errors.add("HTTP方法不能为空");
        } else if (!isValidHttpMethod(webhookClient.getMethod())) {
            errors.add("无效的HTTP方法: " + webhookClient.getMethod());
        }

        if (webhookClient.getUrl() == null || webhookClient.getUrl().trim().isEmpty()) {
            errors.add("请求URL不能为空");
        } else if (!isValidUrl(webhookClient.getUrl())) {
            errors.add("无效的URL格式: " + webhookClient.getUrl());
        }

        if (webhookClient.getTimeout() == null || webhookClient.getTimeout() <= 0) {
            errors.add("超时时间必须大于0");
        }

        if (Boolean.TRUE.equals(webhookClient.getEnableRetry())) {
            if (webhookClient.getMaxRetryCount() == null || webhookClient.getMaxRetryCount() < 0) {
                errors.add("最大重试次数不能为负数");
            }
            if (webhookClient.getRetryInterval() == null || webhookClient.getRetryInterval() <= 0) {
                errors.add("重试间隔必须大于0");
            }
        }

        if (Boolean.TRUE.equals(webhookClient.getEnableAsync())) {
            if (webhookClient.getCallbackUrl() == null || webhookClient.getCallbackUrl().trim().isEmpty()) {
                errors.add("异步回调URL不能为空");
            } else if (!isValidUrl(webhookClient.getCallbackUrl())) {
                errors.add("无效的回调URL格式: " + webhookClient.getCallbackUrl());
            }
            if (webhookClient.getCallbackTimeout() == null || webhookClient.getCallbackTimeout() <= 0) {
                errors.add("回调超时时间必须大于0");
            }
        }

        // 验证解析规则
        if (Boolean.TRUE.equals(webhookClient.getEnableParsing()) && webhookClient.getParsingRules() != null) {
            // TODO: 验证JSON Path表达式
        }

        // 验证认证配置
        if (webhookClient.getAuthenticationConfig() != null && !webhookClient.getAuthenticationConfig().trim().isEmpty()) {
            try {
                // 尝试使用新的认证处理器解析
                AuthenticationHandler.parseConfig(webhookClient.getAuthenticationConfig());
                // 验证认证配置的必要字段
                // 这里可以添加对认证配置的更详细的验证
            } catch (Exception e) {
                // 如果新处理器解析失败，尝试使用旧的方式
                try {
                    AuthenticationUtil.parseConfig(webhookClient.getAuthenticationConfig());
                } catch (Exception e2) {
                    errors.add("认证配置格式错误: " + e.getMessage());
                }
            }
        }

        if (errors.isEmpty()) {
            return ValidationResult.success();
        } else {
            return ValidationResult.failure(errors);
        }
    }

    @Override
    @Transactional
    public Object testClient(WebhookClient webhookClient, Object testData) {
        log.info("Testing webhook client: {}", webhookClient.getName());

        CallRequest testRequest;

        if (testData instanceof CallRequest) {
            // 如果传入的是CallRequest对象，直接使用
            testRequest = (CallRequest) testData;
            log.debug("Using CallRequest directly: {}", testRequest);
        } else if (testData instanceof Map) {
            Map<String, Object> testDataMap = (Map<String, Object>) testData;

            // 检查是否是包含CallRequest字段的Map
            // 如果是，尝试构建完整的CallRequest
            if (testDataMap.containsKey("context") || testDataMap.containsKey("headers") ||
                testDataMap.containsKey("params") || testDataMap.containsKey("body") ||
                testDataMap.containsKey("forceSync") || testDataMap.containsKey("timeout") ||
                testDataMap.containsKey("traceId")) {

                // 构建CallRequest
                CallRequest.CallRequestBuilder builder = CallRequest.builder();

                if (testDataMap.containsKey("context") && testDataMap.get("context") instanceof Map) {
                    builder.context((Map<String, Object>) testDataMap.get("context"));
                } else if (testDataMap.containsKey("context")) {
                    // 如果context不是Map，创建包含该值的Map
                    builder.context(Collections.singletonMap("context", testDataMap.get("context")));
                } else {
                    // 如果没有context字段，整个Map作为context（向后兼容）
                    builder.context(testDataMap);
                }

                if (testDataMap.containsKey("headers") && testDataMap.get("headers") instanceof Map) {
                    builder.headers((Map<String, String>) testDataMap.get("headers"));
                }

                if (testDataMap.containsKey("params") && testDataMap.get("params") instanceof Map) {
                    builder.params((Map<String, String>) testDataMap.get("params"));
                }

                if (testDataMap.containsKey("body") && testDataMap.get("body") instanceof String) {
                    builder.body((String) testDataMap.get("body"));
                }

                if (testDataMap.containsKey("callbackUrl") && testDataMap.get("callbackUrl") instanceof String) {
                    builder.callbackUrl((String) testDataMap.get("callbackUrl"));
                }

                if (testDataMap.containsKey("callbackTimeout") && testDataMap.get("callbackTimeout") instanceof Integer) {
                    builder.callbackTimeout((Integer) testDataMap.get("callbackTimeout"));
                }

                if (testDataMap.containsKey("skipRetry") && testDataMap.get("skipRetry") instanceof Boolean) {
                    builder.skipRetry((Boolean) testDataMap.get("skipRetry"));
                }

                if (testDataMap.containsKey("forceSync") && testDataMap.get("forceSync") instanceof Boolean) {
                    builder.forceSync((Boolean) testDataMap.get("forceSync"));
                }

                if (testDataMap.containsKey("timeout") && testDataMap.get("timeout") instanceof Integer) {
                    builder.timeout((Integer) testDataMap.get("timeout"));
                }

                if (testDataMap.containsKey("traceId") && testDataMap.get("traceId") instanceof String) {
                    builder.traceId((String) testDataMap.get("traceId"));
                }

                testRequest = builder.build();
                log.debug("Built CallRequest from Map: {}", testRequest);
            } else {
                // 普通Map，作为context处理（向后兼容）
                Map<String, Object> context = testDataMap;
                log.debug("Using entire Map as context: {}", context);
                testRequest = CallRequest.builder()
                        .context(context)
                        .build();
            }
        } else {
            // 其他类型，创建默认请求
            Map<String, Object> context = Collections.singletonMap("test", testData);
            testRequest = CallRequest.builder()
                    .context(context)
                    .forceSync(true)
                    .build();
            log.debug("Created default CallRequest for non-Map data: {}", testRequest);
        }

        // 执行测试调用
        return executeSync(webhookClient, testRequest);
    }

    // 辅助方法：创建调用记录
    private CallRecord createCallRecord(WebhookClient webhookClient, CallRequest callRequest, String callType) {
        return CallRecord.builder()
                .id(UUID.randomUUID().toString())
                .client(webhookClient)
                .clientName(webhookClient.getName())
                .clientEnabled(webhookClient.getEnabled())
                .method(webhookClient.getMethod())
                .url(webhookClient.getUrl())
                .callType(callType)
                .status("pending")
                .retryCount(0)
                .createdBy("system") // TODO: 从安全上下文获取
                .updatedBy("system") // TODO: 从安全上下文获取
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // 辅助方法：准备请求头
    private Map<String, String> prepareRequestHeaders(WebhookClient webhookClient, CallRequest callRequest, Map<String, Object> context) {
        Map<String, String> headers = new HashMap<>();

        // 添加客户端配置的headers
        if (webhookClient.getHeaders() != null) {
            // 解析格式为 "key: value" 每行的headers
            String[] headerLines = webhookClient.getHeaders().split("\n");
            for (String line : headerLines) {
                line = line.trim();
                if (!line.isEmpty()) {
                    int colonIndex = line.indexOf(":");
                    if (colonIndex > 0) {
                        String key = line.substring(0, colonIndex).trim();
                        String value = line.substring(colonIndex + 1).trim();
                        headers.put(key, value);
                    }
                }
            }
        }

        // 添加调用请求中的headers（会覆盖客户端配置）
        if (callRequest.getHeaders() != null) {
            headers.putAll(callRequest.getHeaders());
        }

        // 添加默认的Content-Type（如果未指定且请求体非空）
        if (!headers.containsKey("Content-Type") && webhookClient.getContentType() != null) {
            headers.put("Content-Type", webhookClient.getContentType());
        }

        // 应用变量替换
        return variableReplacer.replaceVariablesInMap(headers, context);
    }

    // 辅助方法：准备请求参数
    private Map<String, String> prepareRequestParams(WebhookClient webhookClient, CallRequest callRequest, Map<String, Object> context) {
        Map<String, String> params = new HashMap<>();

        // 添加客户端配置的params
        if (webhookClient.getParams() != null) {
            // 解析格式为 "key=value" 用&分隔的params
            String[] paramPairs = webhookClient.getParams().split("&");
            for (String pair : paramPairs) {
                pair = pair.trim();
                if (!pair.isEmpty()) {
                    int equalsIndex = pair.indexOf("=");
                    if (equalsIndex > 0) {
                        String key = pair.substring(0, equalsIndex).trim();
                        String value = pair.substring(equalsIndex + 1).trim();
                        params.put(key, value);
                    } else {
                        // 如果没有等号，只包含key，value为空
                        params.put(pair.trim(), "");
                    }
                }
            }
        }

        // 添加调用请求中的params（会覆盖客户端配置）
        if (callRequest.getParams() != null) {
            params.putAll(callRequest.getParams());
        }

        // 应用变量替换
        return variableReplacer.replaceVariablesInMap(params, context);
    }

    // 辅助方法：准备请求体
    private String prepareRequestBody(WebhookClient webhookClient, CallRequest callRequest, Map<String, Object> context) {
        String body = webhookClient.getBody();

        // 如果调用请求中有自定义body，使用自定义body
        if (callRequest.getBody() != null) {
            body = callRequest.getBody();
        }

        // 应用变量替换
        return variableReplacer.replaceVariables(body, context);
    }

    // 辅助方法：准备URL
    private String prepareUrl(WebhookClient webhookClient, CallRequest callRequest, Map<String, Object> context) {
        String url = webhookClient.getUrl();
        return variableReplacer.replaceVariablesInUrl(url, context);
    }

    // 辅助方法：执行HTTP调用（简化实现）
    private HttpClientResult executeHttpCall(String method, String url, Map<String, String> headers,
                                             Map<String, String> params, String body, Integer defaultTimeout, Integer customTimeout) {
        int timeout = customTimeout != null ? customTimeout : (defaultTimeout != null ? defaultTimeout : 30000);
        HttpClientResult result = new HttpClientResult();
        long startTime = System.currentTimeMillis();

        try {
            // 构建完整的URL（为GET请求添加查询参数）
            String fullUrl = url;
            if ("GET".equalsIgnoreCase(method) && params != null && !params.isEmpty()) {
                StringBuilder queryString = new StringBuilder();
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    if (queryString.length() > 0) {
                        queryString.append("&");
                    }
                    queryString.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8.name()));
                    queryString.append("=");
                    queryString.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.name()));
                }
                fullUrl = url + (url.contains("?") ? "&" : "?") + queryString.toString();
            }

            URL urlObj = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) urlObj.openConnection();
            connection.setRequestMethod(method.toUpperCase());
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.setDoInput(true);

            // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    connection.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }

            // 对于POST/PUT/PATCH请求，发送请求体
            if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
                connection.setDoOutput(true);
                // 如果有请求体，使用请求体；否则使用参数作为form-urlencoded
                if (body != null && !body.trim().isEmpty()) {
                    try (OutputStream os = connection.getOutputStream()) {
                        byte[] input = body.getBytes(StandardCharsets.UTF_8);
                        os.write(input, 0, input.length);
                    }
                } else if (params != null && !params.isEmpty() && !"GET".equalsIgnoreCase(method)) {
                    // 将参数编码为form-urlencoded
                    StringBuilder formData = new StringBuilder();
                    for (Map.Entry<String, String> entry : params.entrySet()) {
                        if (formData.length() > 0) {
                            formData.append("&");
                        }
                        formData.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8.name()));
                        formData.append("=");
                        formData.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.name()));
                    }
                    connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                    try (OutputStream os = connection.getOutputStream()) {
                        byte[] input = formData.toString().getBytes(StandardCharsets.UTF_8);
                        os.write(input, 0, input.length);
                    }
                }
            }

            // 获取响应
            int responseCode = connection.getResponseCode();
            result.setStatusCode(responseCode);
            result.setSuccess(responseCode >= 200 && responseCode < 300);

            // 读取响应体
            StringBuilder responseBody = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(
                            result.isSuccess() ? connection.getInputStream() : connection.getErrorStream(),
                            StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    responseBody.append(line);
                }
            }
            result.setResponseBody(responseBody.toString());

            // 读取响应头
            Map<String, String> responseHeaders = new HashMap<>();
            for (Map.Entry<String, List<String>> entry : connection.getHeaderFields().entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                    responseHeaders.put(entry.getKey(), String.join(", ", entry.getValue()));
                }
            }
            result.setResponseHeaders(responseHeaders);

            // 设置错误信息（如果失败）
            if (!result.isSuccess()) {
                result.setErrorMessage("HTTP " + responseCode + ": " + connection.getResponseMessage());
            }

        } catch (Exception e) {
            log.error("HTTP调用失败: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setStatusCode(0);
            result.setErrorMessage("调用失败: " + e.getMessage());
        }

        long endTime = System.currentTimeMillis();
        result.setDuration((int) (endTime - startTime));
        return result;
    }

    // 辅助方法：更新调用记录
    private void updateCallRecordWithResult(CallRecord callRecord, HttpClientResult httpResult, Map<String, Object> parsedData, List<Map<String, Object>> executionLogs) {
        callRecord.setStatus(httpResult.isSuccess() ? "success" : "failure");
        callRecord.setStatusCode(httpResult.getStatusCode());
        callRecord.setDuration(httpResult.getDuration());
        callRecord.setResponseBody(httpResult.getResponseBody());

        // 保存响应头
        if (httpResult.getResponseHeaders() != null) {
            callRecord.setResponseHeaders(mapToJson(httpResult.getResponseHeaders()));
        }

        // 保存解析数据
        if (parsedData != null && !parsedData.isEmpty()) {
            callRecord.setParsedData(mapToJson(parsedData));
        }

        if (!httpResult.isSuccess() && httpResult.getErrorMessage() != null) {
            callRecord.setErrorMessage(httpResult.getErrorMessage());
        }

        // 保存执行日志
        if (executionLogs != null && !executionLogs.isEmpty()) {
            callRecord.setExecutionLogs(listToJson(executionLogs));
        }

        callRecord.setUpdatedAt(LocalDateTime.now());
    }

    // 辅助方法：解析解析规则字符串
    private List<com.ynet.webhook.dto.WebhookClientCreateRequest.ParsingRule> parseParsingRules(String parsingRulesJson) {
        // TODO: 实现JSON解析
        return Collections.emptyList();
    }

    // 辅助方法：验证HTTP方法
    private boolean isValidHttpMethod(String method) {
        return new HashSet<>(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "HEAD", "OPTIONS")).contains(method.toUpperCase());
    }

    // 辅助方法：验证URL格式
    private boolean isValidUrl(String url) {
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 辅助方法：将Map转换为JSON字符串
    private String mapToJson(Map<String, ?> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        int index = 0;
        for (Map.Entry<String, ?> entry : map.entrySet()) {
            if (index > 0) {
                sb.append(",");
            }
            sb.append("\"").append(entry.getKey().replace("\"", "\\\"")).append("\":");
            Object value = entry.getValue();
            appendJsonValue(sb, value);
            index++;
        }
        sb.append("}");
        return sb.toString();
    }

    // 辅助方法：将值追加为JSON格式
    private void appendJsonValue(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String) {
            sb.append("\"").append(value.toString().replace("\"", "\\\"").replace("\n", "\\n")).append("\"");
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Map) {
            // 递归处理嵌套Map
            sb.append(mapToJson((Map<String, ?>) value));
        } else if (value instanceof List) {
            // 处理列表
            sb.append(listToJson((List<?>) value));
        } else {
            // 其他复杂对象，转换为字符串
            sb.append("\"").append(value.toString().replace("\"", "\\\"")).append("\"");
        }
    }

    // 辅助方法：将List转换为JSON字符串
    private String listToJson(List<?> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            appendJsonValue(sb, list.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    // 辅助方法：将JSON字符串解析为Map
    private Map<String, String> parseJsonToMap(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse JSON to Map: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    // 辅助方法：添加执行日志
    private void addExecutionLog(List<Map<String, Object>> executionLogs, String level, String message, Map<String, Object> details) {
        Map<String, Object> logEntry = new HashMap<>();
        logEntry.put("timestamp", LocalDateTime.now().toString());
        logEntry.put("level", level);
        logEntry.put("message", message);
        if (details != null && !details.isEmpty()) {
            logEntry.put("details", details);
        }
        executionLogs.add(logEntry);
        log.debug("Execution Log [{}]: {} - {}", level, message, details);
    }

    // HTTP调用结果类
    private static class HttpClientResult {
        private boolean success;
        private int statusCode;
        private int duration; // 毫秒
        private String responseBody;
        private Map<String, String> responseHeaders;
        private String errorMessage;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public void setStatusCode(int statusCode) {
            this.statusCode = statusCode;
        }

        public int getDuration() {
            return duration;
        }

        public void setDuration(int duration) {
            this.duration = duration;
        }

        public String getResponseBody() {
            return responseBody;
        }

        public void setResponseBody(String responseBody) {
            this.responseBody = responseBody;
        }

        public Map<String, String> getResponseHeaders() {
            return responseHeaders;
        }

        public void setResponseHeaders(Map<String, String> responseHeaders) {
            this.responseHeaders = responseHeaders;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    /**
     * 将新的签名配置转换为旧的AuthenticationConfig格式
     */
    private static AuthenticationConfig convertToLegacyConfig(SignatureAuthConfig config) {
        AuthenticationConfig legacyConfig = new AuthenticationConfig();
        legacyConfig.setEnabled(config.getEnabled());
        legacyConfig.setAlgorithm(config.getAlgorithm());
        legacyConfig.setSecret(config.getSecret());
        legacyConfig.setSignaturePosition(config.getSignaturePosition());
        legacyConfig.setSignatureKey(config.getSignatureKey());
        legacyConfig.setCustomScript(config.getCustomScript());
        legacyConfig.setDataSource(config.getDataSource());
        legacyConfig.setIncludeTimestamp(config.getIncludeTimestamp());
        legacyConfig.setIncludeNonce(config.getIncludeNonce());
        legacyConfig.setHeaderWhitelist(config.getHeaderWhitelist());
        legacyConfig.setParamWhitelist(config.getParamWhitelist());
        return legacyConfig;
    }
}