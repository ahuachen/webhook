package com.example.webhook.repository;

import com.example.webhook.model.CallRecord;
import com.example.webhook.model.WebhookClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Webhook 调用记录数据访问接口
 */
@Repository
public interface CallRecordRepository extends JpaRepository<CallRecord, String> {

    /**
     * 根据客户端查找调用记录
     */
    List<CallRecord> findByClient(WebhookClient client);

    /**
     * 根据客户端ID查找调用记录
     */
    List<CallRecord> findByClientId(String clientId);

    /**
     * 根据客户端ID分页查询调用记录
     */
    Page<CallRecord> findByClientId(String clientId, Pageable pageable);

    /**
     * 根据客户端名称查找调用记录
     */
    List<CallRecord> findByClientNameContainingIgnoreCase(String clientName);

    /**
     * 根据状态查找调用记录
     */
    List<CallRecord> findByStatus(String status);

    /**
     * 根据状态分页查询调用记录
     */
    Page<CallRecord> findByStatus(String status, Pageable pageable);

    /**
     * 根据调用类型查找调用记录
     */
    List<CallRecord> findByCallType(String callType);

    /**
     * 根据调用类型分页查询调用记录
     */
    Page<CallRecord> findByCallType(String callType, Pageable pageable);

    /**
     * 根据客户端ID和状态查找调用记录
     */
    List<CallRecord> findByClientIdAndStatus(String clientId, String status);

    /**
     * 根据客户端ID和状态分页查询调用记录
     */
    Page<CallRecord> findByClientIdAndStatus(String clientId, String status, Pageable pageable);

    /**
     * 根据创建时间范围查找调用记录
     */
    List<CallRecord> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 根据创建时间范围分页查询调用记录
     */
    Page<CallRecord> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * 根据客户端ID和创建时间范围查找调用记录
     */
    List<CallRecord> findByClientIdAndCreatedAtBetween(String clientId, LocalDateTime start, LocalDateTime end);

    /**
     * 根据状态码查找调用记录
     */
    List<CallRecord> findByStatusCode(Integer statusCode);

    /**
     * 根据状态码范围查找调用记录
     */
    List<CallRecord> findByStatusCodeBetween(Integer minStatusCode, Integer maxStatusCode);

    /**
     * 根据创建时间倒序查找所有调用记录
     */
    List<CallRecord> findAllByOrderByCreatedAtDesc();

    /**
     * 根据更新时间倒序查找所有调用记录
     */
    List<CallRecord> findAllByOrderByUpdatedAtDesc();

    /**
     * 根据调用耗时升序排序
     */
    List<CallRecord> findAllByOrderByDurationAsc();

    /**
     * 根据调用耗时降序排序
     */
    List<CallRecord> findAllByOrderByDurationDesc();

    /**
     * 统计指定客户端的调用记录数量
     */
    long countByClientId(String clientId);

    /**
     * 统计指定客户端和状态的调用记录数量
     */
    long countByClientIdAndStatus(String clientId, String status);

    /**
     * 统计所有调用记录数量
     */
    @Query("SELECT COUNT(cr) FROM CallRecord cr")
    long countAll();

    /**
     * 统计成功调用记录数量
     */
    @Query("SELECT COUNT(cr) FROM CallRecord cr WHERE cr.status = 'success'")
    long countSuccess();

    /**
     * 统计失败调用记录数量
     */
    @Query("SELECT COUNT(cr) FROM CallRecord cr WHERE cr.status = 'failure'")
    long countFailure();

    /**
     * 统计超时调用记录数量
     */
    @Query("SELECT COUNT(cr) FROM CallRecord cr WHERE cr.status = 'timeout'")
    long countTimeout();

    /**
     * 统计平均调用耗时
     */
    @Query("SELECT AVG(cr.duration) FROM CallRecord cr WHERE cr.duration IS NOT NULL AND cr.status = 'success'")
    Double averageDuration();

    /**
     * 统计指定客户端的平均调用耗时
     */
    @Query("SELECT AVG(cr.duration) FROM CallRecord cr WHERE cr.client.id = :clientId AND cr.duration IS NOT NULL AND cr.status = 'success'")
    Double averageDurationByClientId(@Param("clientId") String clientId);

    /**
     * 根据客户端名称、URL或错误信息搜索调用记录
     */
    @Query("SELECT cr FROM CallRecord cr WHERE " +
            "LOWER(cr.clientName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(cr.url) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(cr.errorMessage) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(cr.responseBody) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<CallRecord> searchByKeyword(String keyword);

    /**
     * 根据客户端名称、URL或错误信息搜索调用记录（分页）
     */
    @Query("SELECT cr FROM CallRecord cr WHERE " +
            "LOWER(cr.clientName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(cr.url) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(cr.errorMessage) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(cr.responseBody) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<CallRecord> searchByKeyword(String keyword, Pageable pageable);

    /**
     * 查找最近N条调用记录
     */
    @Query("SELECT cr FROM CallRecord cr ORDER BY cr.createdAt DESC")
    List<CallRecord> findRecentRecords(Pageable pageable);

    /**
     * 查找指定客户端的最近N条调用记录
     */
    @Query("SELECT cr FROM CallRecord cr WHERE cr.client.id = :clientId ORDER BY cr.createdAt DESC")
    List<CallRecord> findRecentRecordsByClientId(@Param("clientId") String clientId, Pageable pageable);

    /**
     * 根据重试次数查找调用记录
     */
    List<CallRecord> findByRetryCountGreaterThan(Integer retryCount);

    /**
     * 查找需要重试的调用记录（失败状态且重试次数小于最大重试次数）
     */
    @Query("SELECT cr FROM CallRecord cr WHERE cr.status = 'failure' AND cr.retryCount < :maxRetryCount")
    List<CallRecord> findRecordsForRetry(@Param("maxRetryCount") Integer maxRetryCount);

    /**
     * 统计每日调用量
     */
    @Query("SELECT DATE(cr.createdAt) as callDate, COUNT(cr) as callCount " +
            "FROM CallRecord cr " +
            "WHERE cr.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY DATE(cr.createdAt) " +
            "ORDER BY callDate DESC")
    List<Object[]> countCallsByDate(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}