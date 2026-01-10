package com.ynet.webhook.service.impl;

import com.ynet.webhook.dto.*;
import com.ynet.webhook.engine.CallExecutor;
import com.ynet.webhook.model.WebhookClient;
import com.ynet.webhook.repository.WebhookClientRepository;
import com.ynet.webhook.service.WebhookClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Webhook 客户端配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookClientServiceImpl implements WebhookClientService {

    private final WebhookClientRepository webhookClientRepository;
    private final CallExecutor callExecutor;

    @Override
    @Transactional
    public WebhookClientResponse createWebhookClient(WebhookClientCreateRequest request) {
        log.info("Creating webhook client with name: {}", request.getName());

        // 验证名称是否已存在
        if (webhookClientRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Webhook客户端名称已存在: " + request.getName());
        }

        // 创建实体
        WebhookClient entity = WebhookClient.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .description(request.getDescription())
                .method(request.getMethod())
                .url(request.getUrl())
                .enabled(request.getEnabled())
                .timeout(request.getTimeout())
                .enableRetry(request.getEnableRetry())
                .maxRetryCount(request.getMaxRetryCount())
                .retryInterval(request.getRetryInterval())
                .contentType(request.getContentType())
                .headers(convertHeadersToString(request.getHeaders()))
                .body(request.getBody())
                .params(convertParamsToString(request.getParams()))
                .enableParsing(request.getEnableParsing())
                .parsingRules(convertParsingRulesToString(request.getParsingRules()))
                .enableAsync(request.getEnableAsync())
                .callbackUrl(request.getCallbackUrl())
                .callbackTimeout(request.getCallbackTimeout())
                .authenticationConfig(request.getAuthenticationConfig())
                .createdBy("system") // TODO: 从安全上下文获取
                .updatedBy("system") // TODO: 从安全上下文获取
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // 验证客户端配置
        CallExecutor.ValidationResult validationResult = callExecutor.validateClient(entity);
        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Webhook客户端配置验证失败: " + validationResult.getMessage());
        }

        // 保存到数据库
        WebhookClient savedEntity = webhookClientRepository.save(entity);
        log.info("Webhook client created with id: {}", savedEntity.getId());

        return WebhookClientResponse.fromEntity(savedEntity);
    }

    @Override
    @Transactional
    public WebhookClientResponse updateWebhookClient(String id, WebhookClientUpdateRequest request) {
        log.info("Updating webhook client with id: {}", id);

        WebhookClient entity = webhookClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + id));

        // 如果名称变更，验证新名称是否已存在（排除当前ID）
        if (StringUtils.hasText(request.getName()) && !request.getName().equals(entity.getName())) {
            if (webhookClientRepository.existsByNameAndIdNot(request.getName(), id)) {
                throw new IllegalArgumentException("Webhook客户端名称已存在: " + request.getName());
            }
        }

        // 更新字段
        if (StringUtils.hasText(request.getName())) {
            entity.setName(request.getName());
        }
        if (StringUtils.hasText(request.getDescription())) {
            entity.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getMethod())) {
            entity.setMethod(request.getMethod());
        }
        if (StringUtils.hasText(request.getUrl())) {
            entity.setUrl(request.getUrl());
        }
        if (request.getEnabled() != null) {
            entity.setEnabled(request.getEnabled());
        }
        if (request.getTimeout() != null) {
            entity.setTimeout(request.getTimeout());
        }
        if (request.getEnableRetry() != null) {
            entity.setEnableRetry(request.getEnableRetry());
        }
        if (request.getMaxRetryCount() != null) {
            entity.setMaxRetryCount(request.getMaxRetryCount());
        }
        if (request.getRetryInterval() != null) {
            entity.setRetryInterval(request.getRetryInterval());
        }
        if (StringUtils.hasText(request.getContentType())) {
            entity.setContentType(request.getContentType());
        }
        if (request.getHeaders() != null) {
            entity.setHeaders(convertHeadersToStringFromUpdateRequest(request.getHeaders()));
        }
        if (request.getBody() != null) {
            entity.setBody(request.getBody());
        }
        if (request.getParams() != null) {
            entity.setParams(convertParamsToStringFromUpdateRequest(request.getParams()));
        }
        if (request.getEnableParsing() != null) {
            entity.setEnableParsing(request.getEnableParsing());
        }
        if (request.getParsingRules() != null) {
            entity.setParsingRules(convertParsingRulesToStringFromUpdateRequest(request.getParsingRules()));
        }
        if (request.getEnableAsync() != null) {
            entity.setEnableAsync(request.getEnableAsync());
        }
        if (request.getCallbackUrl() != null) {
            entity.setCallbackUrl(request.getCallbackUrl());
        }
        if (request.getCallbackTimeout() != null) {
            entity.setCallbackTimeout(request.getCallbackTimeout());
        }
        if (request.getAuthenticationConfig() != null) {
            entity.setAuthenticationConfig(request.getAuthenticationConfig());
        }

        entity.setUpdatedBy("system"); // TODO: 从安全上下文获取
        entity.setUpdatedAt(LocalDateTime.now());

        // 验证更新后的配置
        CallExecutor.ValidationResult validationResult = callExecutor.validateClient(entity);
        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Webhook客户端配置验证失败: " + validationResult.getMessage());
        }

        WebhookClient updatedEntity = webhookClientRepository.save(entity);
        log.info("Webhook client updated with id: {}", updatedEntity.getId());

        return WebhookClientResponse.fromEntity(updatedEntity);
    }

    @Override
    @Transactional
    public void deleteWebhookClient(String id) {
        log.info("Deleting webhook client with id: {}", id);

        if (!webhookClientRepository.existsById(id)) {
            throw new IllegalArgumentException("Webhook客户端不存在: " + id);
        }

        webhookClientRepository.deleteById(id);
        log.info("Webhook client deleted with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public WebhookClientResponse getWebhookClientById(String id) {
        log.debug("Getting webhook client with id: {}", id);

        WebhookClient entity = webhookClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + id));

        return WebhookClientResponse.fromEntity(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebhookClientResponse> getAllWebhookClients() {
        log.debug("Getting all webhook clients");

        List<WebhookClientResponse> responses = webhookClientRepository.findAll().stream()
                .map(WebhookClientResponse::fromEntity)
                .collect(Collectors.toList());

        // 遍历列表，从每个 response 的 body 中提取变量占位符
        for (WebhookClientResponse response : responses) {
            if (response.getBody() != null) {
                Map<String, String> variables = extractVariablesFromJson(response.getBody());
                response.setVariables(variables);
            } else {
                response.setVariables(Collections.emptyMap());
            }
        }

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WebhookClientResponse> getWebhookClients(Pageable pageable) {
        log.debug("Getting webhook clients with pageable: {}", pageable);

        return webhookClientRepository.findAll(pageable)
                .map(WebhookClientResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebhookClientResponse> searchWebhookClientsByName(String name) {
        log.debug("Searching webhook clients by name: {}", name);

        if (!StringUtils.hasText(name)) {
            return getAllWebhookClients();
        }

        return webhookClientRepository.findByNameContainingIgnoreCase(name).stream()
                .map(WebhookClientResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebhookClientResponse> getWebhookClientsByEnabled(Boolean enabled) {
        log.debug("Getting webhook clients by enabled: {}", enabled);

        if (enabled == null) {
            return getAllWebhookClients();
        }

        return webhookClientRepository.findByEnabled(enabled).stream()
                .map(WebhookClientResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WebhookClientResponse enableWebhookClient(String id) {
        log.info("Enabling webhook client with id: {}", id);

        WebhookClient entity = webhookClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + id));

        if (Boolean.TRUE.equals(entity.getEnabled())) {
            log.warn("Webhook client already enabled: {}", id);
            return WebhookClientResponse.fromEntity(entity);
        }

        entity.setEnabled(true);
        entity.setUpdatedBy("system"); // TODO: 从安全上下文获取
        entity.setUpdatedAt(LocalDateTime.now());

        WebhookClient updatedEntity = webhookClientRepository.save(entity);
        log.info("Webhook client enabled with id: {}", id);

        return WebhookClientResponse.fromEntity(updatedEntity);
    }

    @Override
    @Transactional
    public WebhookClientResponse disableWebhookClient(String id) {
        log.info("Disabling webhook client with id: {}", id);

        WebhookClient entity = webhookClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + id));

        if (Boolean.FALSE.equals(entity.getEnabled())) {
            log.warn("Webhook client already disabled: {}", id);
            return WebhookClientResponse.fromEntity(entity);
        }

        entity.setEnabled(false);
        entity.setUpdatedBy("system"); // TODO: 从安全上下文获取
        entity.setUpdatedAt(LocalDateTime.now());

        WebhookClient updatedEntity = webhookClientRepository.save(entity);
        log.info("Webhook client disabled with id: {}", id);

        return WebhookClientResponse.fromEntity(updatedEntity);
    }

    @Override
    @Transactional
    public Object testWebhookClient(String id, Object testData) {
        log.info("Testing webhook client with id: {}", id);

        WebhookClient entity = webhookClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + id));

        return callExecutor.testClient(entity, testData);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validateWebhookClient(WebhookClient webhookClient) {
        log.debug("Validating webhook client: {}", webhookClient.getId());

        CallExecutor.ValidationResult validationResult = callExecutor.validateClient(webhookClient);
        return validationResult.isValid();
    }

    @Override
    @Transactional
    public WebhookClientResponse duplicateWebhookClient(String id) {
        log.info("Duplicating webhook client with id: {}", id);

        WebhookClient sourceEntity = webhookClientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Webhook客户端不存在: " + id));

        // 生成新的名称（原名称 + " - 副本"）
        String newName = sourceEntity.getName() + " - 副本";
        int counter = 1;
        while (webhookClientRepository.existsByName(newName)) {
            newName = sourceEntity.getName() + " - 副本(" + counter + ")";
            counter++;
        }

        // 创建副本
        WebhookClient duplicateEntity = WebhookClient.builder()
                .id(UUID.randomUUID().toString())
                .name(newName)
                .description(sourceEntity.getDescription())
                .method(sourceEntity.getMethod())
                .url(sourceEntity.getUrl())
                .enabled(false) // 副本默认禁用
                .timeout(sourceEntity.getTimeout())
                .enableRetry(sourceEntity.getEnableRetry())
                .maxRetryCount(sourceEntity.getMaxRetryCount())
                .retryInterval(sourceEntity.getRetryInterval())
                .contentType(sourceEntity.getContentType())
                .headers(sourceEntity.getHeaders())
                .body(sourceEntity.getBody())
                .params(sourceEntity.getParams())
                .enableParsing(sourceEntity.getEnableParsing())
                .parsingRules(sourceEntity.getParsingRules())
                .enableAsync(sourceEntity.getEnableAsync())
                .callbackUrl(sourceEntity.getCallbackUrl())
                .callbackTimeout(sourceEntity.getCallbackTimeout())
                .createdBy("system") // TODO: 从安全上下文获取
                .updatedBy("system") // TODO: 从安全上下文获取
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        WebhookClient savedEntity = webhookClientRepository.save(duplicateEntity);
        log.info("Webhook client duplicated, new id: {}", savedEntity.getId());

        return WebhookClientResponse.fromEntity(savedEntity);
    }

    @Override
    @Transactional
    public String exportWebhookClients(List<String> ids) {
        log.info("Exporting webhook clients: {}", ids);

        List<WebhookClient> entities = webhookClientRepository.findAllById(ids);
        if (entities.isEmpty()) {
            throw new IllegalArgumentException("未找到要导出的Webhook客户端");
        }

        // TODO: 实现实际的导出逻辑，转换为JSON或其他格式
        return "导出功能待实现";
    }

    @Override
    @Transactional
    public List<WebhookClientResponse> importWebhookClients(String importData) {
        log.info("Importing webhook clients");

        // TODO: 实现实际的导入逻辑，解析导入数据并创建客户端
        throw new UnsupportedOperationException("导入功能待实现");
    }

    @Override
    @Transactional(readOnly = true)
    public long countWebhookClients() {
        return webhookClientRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countEnabledWebhookClients() {
        return webhookClientRepository.countByEnabledTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public long countDisabledWebhookClients() {
        return webhookClientRepository.countByEnabledFalse();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return webhookClientRepository.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndIdNot(String name, String id) {
        return webhookClientRepository.existsByNameAndIdNot(name, id);
    }

    // 辅助方法：转换请求头列表为JSON字符串
    private String convertHeadersToString(List<WebhookClientCreateRequest.HeaderItem> headers) {
        if (headers == null || headers.isEmpty()) {
            return null;
        }

        // 简单实现：转换为key:value格式的字符串
        // 实际应该使用JSON序列化
        return headers.stream()
                .map(item -> item.getKey() + ": " + item.getValue())
                .collect(Collectors.joining("\n"));
    }

    // 辅助方法：转换请求参数列表为JSON字符串
    private String convertParamsToString(List<WebhookClientCreateRequest.ParamItem> params) {
        if (params == null || params.isEmpty()) {
            return null;
        }

        // 简单实现：转换为key=value格式的字符串
        return params.stream()
                .map(item -> item.getKey() + "=" + item.getValue())
                .collect(Collectors.joining("&"));
    }

    // 辅助方法：转换解析规则列表为JSON字符串
    private String convertParsingRulesToString(List<WebhookClientCreateRequest.ParsingRule> parsingRules) {
        if (parsingRules == null || parsingRules.isEmpty()) {
            return null;
        }

        // 简单实现：转换为JSON格式的字符串
        // 实际应该使用JSON序列化
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < parsingRules.size(); i++) {
            WebhookClientCreateRequest.ParsingRule rule = parsingRules.get(i);
            sb.append("{")
                    .append("\"path\":\"").append(rule.getPath()).append("\",")
                    .append("\"name\":\"").append(rule.getName()).append("\",")
                    .append("\"type\":\"").append(rule.getType()).append("\",")
                    .append("\"defaultValue\":\"").append(rule.getDefaultValue() != null ? rule.getDefaultValue() : "").append("\"")
                    .append("}");
            if (i < parsingRules.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    // 辅助方法：转换更新请求头列表为JSON字符串
    private String convertHeadersToStringFromUpdateRequest(List<WebhookClientUpdateRequest.HeaderItem> headers) {
        if (headers == null || headers.isEmpty()) {
            return null;
        }

        // 简单实现：转换为key:value格式的字符串
        // 实际应该使用JSON序列化
        return headers.stream()
                .map(item -> item.getKey() + ": " + item.getValue())
                .collect(Collectors.joining("\n"));
    }

    // 辅助方法：转换更新请求参数列表为JSON字符串
    private String convertParamsToStringFromUpdateRequest(List<WebhookClientUpdateRequest.ParamItem> params) {
        if (params == null || params.isEmpty()) {
            return null;
        }

        // 简单实现：转换为key=value格式的字符串
        return params.stream()
                .map(item -> item.getKey() + "=" + item.getValue())
                .collect(Collectors.joining("&"));
    }

    // 辅助方法：转换更新解析规则列表为JSON字符串
    private String convertParsingRulesToStringFromUpdateRequest(List<WebhookClientUpdateRequest.ParsingRule> parsingRules) {
        if (parsingRules == null || parsingRules.isEmpty()) {
            return null;
        }

        // 简单实现：转换为JSON格式的字符串
        // 实际应该使用JSON序列化
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < parsingRules.size(); i++) {
            WebhookClientUpdateRequest.ParsingRule rule = parsingRules.get(i);
            sb.append("{")
                    .append("\"path\":\"").append(rule.getPath()).append("\",")
                    .append("\"name\":\"").append(rule.getName()).append("\",")
                    .append("\"type\":\"").append(rule.getType()).append("\",")
                    .append("\"defaultValue\":\"").append(rule.getDefaultValue() != null ? rule.getDefaultValue() : "").append("\"")
                    .append("}");
            if (i < parsingRules.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * 从 JSON 字符串中提取变量占位符
     * 提取格式为 ${variableName} 的占位符
     * 
     * @param jsonBody JSON 字符串
     * @return 变量映射，key：变量名称，value：变量类型（目前默认为 String）
     */
    private Map<String, String> extractVariablesFromJson(String jsonBody) {
        Map<String, String> variables = new HashMap<>();
        
        if (jsonBody == null || jsonBody.isEmpty()) {
            return variables;
        }

        // 使用正则表达式匹配 ${variableName} 格式的占位符
        // 匹配模式：${...}，其中 ... 是变量名（可以包含字母、数字、下划线）
        Pattern pattern = Pattern.compile("\\$\\{([a-zA-Z_][a-zA-Z0-9_]*)\\}");
        Matcher matcher = pattern.matcher(jsonBody);

        // 提取所有匹配的变量名
        while (matcher.find()) {
            String variableName = matcher.group(1);
            // 目前所有变量类型默认为 String
            variables.put(variableName, "String");
        }

        return variables;
    }
}