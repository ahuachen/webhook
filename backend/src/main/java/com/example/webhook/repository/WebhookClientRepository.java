package com.example.webhook.repository;

import com.example.webhook.model.WebhookClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Webhook 客户端配置数据访问接口
 */
@Repository
public interface WebhookClientRepository extends JpaRepository<WebhookClient, String> {

    /**
     * 根据名称查找 Webhook 客户端（精确匹配）
     */
    Optional<WebhookClient> findByName(String name);

    /**
     * 根据名称模糊查找 Webhook 客户端
     */
    List<WebhookClient> findByNameContainingIgnoreCase(String name);

    /**
     * 根据启用状态查找 Webhook 客户端
     */
    List<WebhookClient> findByEnabled(Boolean enabled);

    /**
     * 根据启用状态分页查询 Webhook 客户端
     */
    Page<WebhookClient> findByEnabled(Boolean enabled, Pageable pageable);

    /**
     * 根据名称和启用状态查找 Webhook 客户端
     */
    List<WebhookClient> findByNameContainingIgnoreCaseAndEnabled(String name, Boolean enabled);

    /**
     * 统计启用的 Webhook 客户端数量
     */
    long countByEnabledTrue();

    /**
     * 统计禁用的 Webhook 客户端数量
     */
    long countByEnabledFalse();

    /**
     * 根据创建时间倒序查找所有 Webhook 客户端
     */
    List<WebhookClient> findAllByOrderByCreatedAtDesc();

    /**
     * 根据更新时间倒序查找所有 Webhook 客户端
     */
    List<WebhookClient> findAllByOrderByUpdatedAtDesc();

    /**
     * 检查指定名称的 Webhook 客户端是否存在
     */
    boolean existsByName(String name);

    /**
     * 检查指定名称且不同ID的 Webhook 客户端是否存在（用于更新时的重复检查）
     */
    boolean existsByNameAndIdNot(String name, String id);

    /**
     * 根据名称、描述或URL搜索 Webhook 客户端
     */
    @Query("SELECT wc FROM WebhookClient wc WHERE " +
            "LOWER(wc.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(wc.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(wc.url) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<WebhookClient> searchByKeyword(String keyword);

    /**
     * 根据名称、描述或URL搜索 Webhook 客户端（分页）
     */
    @Query("SELECT wc FROM WebhookClient wc WHERE " +
            "LOWER(wc.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(wc.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(wc.url) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<WebhookClient> searchByKeyword(String keyword, Pageable pageable);

    /**
     * 查找所有启用的 Webhook 客户端并按名称排序
     */
    List<WebhookClient> findByEnabledTrueOrderByNameAsc();

    /**
     * 根据方法类型查找 Webhook 客户端
     */
    List<WebhookClient> findByMethod(String method);

    /**
     * 根据方法类型和启用状态查找 Webhook 客户端
     */
    List<WebhookClient> findByMethodAndEnabled(String method, Boolean enabled);
}