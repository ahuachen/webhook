package com.example.webhook.service;

import com.example.webhook.dto.WebhookClientCreateRequest;
import com.example.webhook.dto.WebhookClientUpdateRequest;
import com.example.webhook.dto.WebhookClientResponse;
import com.example.webhook.model.WebhookClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Webhook 客户端配置服务接口
 */
public interface WebhookClientService {

    /**
     * 创建 Webhook 客户端配置
     */
    WebhookClientResponse createWebhookClient(WebhookClientCreateRequest request);

    /**
     * 更新 Webhook 客户端配置
     */
    WebhookClientResponse updateWebhookClient(String id, WebhookClientUpdateRequest request);

    /**
     * 删除 Webhook 客户端配置
     */
    void deleteWebhookClient(String id);

    /**
     * 根据ID获取 Webhook 客户端配置
     */
    WebhookClientResponse getWebhookClientById(String id);

    /**
     * 获取所有 Webhook 客户端配置
     */
    List<WebhookClientResponse> getAllWebhookClients();

    /**
     * 分页获取 Webhook 客户端配置
     */
    Page<WebhookClientResponse> getWebhookClients(Pageable pageable);

    /**
     * 根据名称搜索 Webhook 客户端配置
     */
    List<WebhookClientResponse> searchWebhookClientsByName(String name);

    /**
     * 根据启用状态获取 Webhook 客户端配置
     */
    List<WebhookClientResponse> getWebhookClientsByEnabled(Boolean enabled);

    /**
     * 启用 Webhook 客户端配置
     */
    WebhookClientResponse enableWebhookClient(String id);

    /**
     * 禁用 Webhook 客户端配置
     */
    WebhookClientResponse disableWebhookClient(String id);

    /**
     * 测试 Webhook 客户端配置
     */
    Object testWebhookClient(String id, Object testData);

    /**
     * 验证 Webhook 客户端配置
     */
    boolean validateWebhookClient(WebhookClient webhookClient);

    /**
     * 复制 Webhook 客户端配置
     */
    WebhookClientResponse duplicateWebhookClient(String id);

    /**
     * 导出 Webhook 客户端配置
     */
    String exportWebhookClients(List<String> ids);

    /**
     * 导入 Webhook 客户端配置
     */
    List<WebhookClientResponse> importWebhookClients(String importData);

    /**
     * 统计 Webhook 客户端配置数量
     */
    long countWebhookClients();

    /**
     * 统计启用的 Webhook 客户端配置数量
     */
    long countEnabledWebhookClients();

    /**
     * 统计禁用的 Webhook 客户端配置数量
     */
    long countDisabledWebhookClients();

    /**
     * 检查名称是否已存在
     */
    boolean existsByName(String name);

    /**
     * 检查名称是否已存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, String id);
}