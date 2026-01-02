package com.example.webhook.service;

import com.example.webhook.dto.CallRecordResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Webhook 调用记录服务接口
 */
public interface CallRecordService {

    /**
     * 根据ID获取调用记录
     */
    CallRecordResponse getCallRecordById(String id);

    /**
     * 获取所有调用记录
     */
    List<CallRecordResponse> getAllCallRecords();

    /**
     * 分页获取调用记录
     */
    Page<CallRecordResponse> getCallRecords(Pageable pageable);

    /**
     * 根据客户端ID获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByClientId(String clientId);

    /**
     * 根据客户端ID分页获取调用记录
     */
    Page<CallRecordResponse> getCallRecordsByClientId(String clientId, Pageable pageable);

    /**
     * 根据状态获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByStatus(String status);

    /**
     * 根据状态分页获取调用记录
     */
    Page<CallRecordResponse> getCallRecordsByStatus(String status, Pageable pageable);

    /**
     * 根据调用类型获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByCallType(String callType);

    /**
     * 根据调用类型分页获取调用记录
     */
    Page<CallRecordResponse> getCallRecordsByCallType(String callType, Pageable pageable);

    /**
     * 根据客户端ID和状态获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByClientIdAndStatus(String clientId, String status);

    /**
     * 根据客户端ID和状态分页获取调用记录
     */
    Page<CallRecordResponse> getCallRecordsByClientIdAndStatus(String clientId, String status, Pageable pageable);

    /**
     * 根据创建时间范围获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 根据创建时间范围分页获取调用记录
     */
    Page<CallRecordResponse> getCallRecordsByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * 根据客户端ID和创建时间范围获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByClientIdAndCreatedAtBetween(String clientId, LocalDateTime start, LocalDateTime end);

    /**
     * 根据状态码获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByStatusCode(Integer statusCode);

    /**
     * 根据状态码范围获取调用记录
     */
    List<CallRecordResponse> getCallRecordsByStatusCodeBetween(Integer minStatusCode, Integer maxStatusCode);

    /**
     * 根据关键词搜索调用记录
     * 搜索范围：客户端名称、URL、错误信息、响应体
     */
    List<CallRecordResponse> searchCallRecordsByKeyword(String keyword);

    /**
     * 根据关键词搜索调用记录（分页）
     */
    Page<CallRecordResponse> searchCallRecordsByKeyword(String keyword, Pageable pageable);

    /**
     * 获取最近N条调用记录
     */
    List<CallRecordResponse> getRecentCallRecords(int limit);

    /**
     * 获取指定客户端的最近N条调用记录
     */
    List<CallRecordResponse> getRecentCallRecordsByClientId(String clientId, int limit);

    /**
     * 删除调用记录
     */
    void deleteCallRecord(String id);

    /**
     * 批量删除调用记录
     */
    void deleteCallRecords(List<String> ids);

    /**
     * 清除指定客户端的所有调用记录
     */
    void deleteCallRecordsByClientId(String clientId);

    /**
     * 清除指定时间范围之前的调用记录
     */
    void deleteCallRecordsBefore(LocalDateTime dateTime);

    /**
     * 统计所有调用记录数量
     */
    long countCallRecords();

    /**
     * 统计指定客户端的调用记录数量
     */
    long countCallRecordsByClientId(String clientId);

    /**
     * 统计指定客户端和状态的调用记录数量
     */
    long countCallRecordsByClientIdAndStatus(String clientId, String status);

    /**
     * 统计成功调用记录数量
     */
    long countSuccessCallRecords();

    /**
     * 统计失败调用记录数量
     */
    long countFailureCallRecords();

    /**
     * 统计超时调用记录数量
     */
    long countTimeoutCallRecords();

    /**
     * 统计平均调用耗时
     */
    Double getAverageDuration();

    /**
     * 统计指定客户端的平均调用耗时
     */
    Double getAverageDurationByClientId(String clientId);

    /**
     * 统计每日调用量
     */
    List<Map<String, Object>> getDailyCallStatistics(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取调用记录统计摘要
     */
    Map<String, Object> getCallRecordSummary();

    /**
     * 获取指定客户端的调用记录统计摘要
     */
    Map<String, Object> getCallRecordSummaryByClientId(String clientId);

    /**
     * 导出调用记录
     */
    String exportCallRecords(List<String> ids);

    /**
     * 重试失败的调用
     */
    CallRecordResponse retryCall(String callRecordId);
}