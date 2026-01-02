package com.example.webhook.service.impl;

import com.example.webhook.dto.CallRecordResponse;
import com.example.webhook.model.CallRecord;
import com.example.webhook.repository.CallRecordRepository;
import com.example.webhook.service.CallRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Webhook 调用记录服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CallRecordServiceImpl implements CallRecordService {

    private final CallRecordRepository callRecordRepository;

    @Override
    @Transactional(readOnly = true)
    public CallRecordResponse getCallRecordById(String id) {
        log.debug("Getting call record with id: {}", id);

        CallRecord entity = callRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("调用记录不存在: " + id));

        return CallRecordResponse.fromEntity(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getAllCallRecords() {
        log.debug("Getting all call records");

        return callRecordRepository.findAll().stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> getCallRecords(Pageable pageable) {
        log.debug("Getting call records with pageable: {}", pageable);

        return callRecordRepository.findAll(pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByClientId(String clientId) {
        log.debug("Getting call records by clientId: {}", clientId);

        return callRecordRepository.findByClientId(clientId).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> getCallRecordsByClientId(String clientId, Pageable pageable) {
        log.debug("Getting call records by clientId: {} with pageable: {}", clientId, pageable);

        return callRecordRepository.findByClientId(clientId, pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByStatus(String status) {
        log.debug("Getting call records by status: {}", status);

        return callRecordRepository.findByStatus(status).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> getCallRecordsByStatus(String status, Pageable pageable) {
        log.debug("Getting call records by status: {} with pageable: {}", status, pageable);

        return callRecordRepository.findByStatus(status, pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByCallType(String callType) {
        log.debug("Getting call records by callType: {}", callType);

        return callRecordRepository.findByCallType(callType).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> getCallRecordsByCallType(String callType, Pageable pageable) {
        log.debug("Getting call records by callType: {} with pageable: {}", callType, pageable);

        return callRecordRepository.findByCallType(callType, pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByClientIdAndStatus(String clientId, String status) {
        log.debug("Getting call records by clientId: {} and status: {}", clientId, status);

        return callRecordRepository.findByClientIdAndStatus(clientId, status).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> getCallRecordsByClientIdAndStatus(String clientId, String status, Pageable pageable) {
        log.debug("Getting call records by clientId: {}, status: {} with pageable: {}", clientId, status, pageable);

        return callRecordRepository.findByClientIdAndStatus(clientId, status, pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByCreatedAtBetween(LocalDateTime start, LocalDateTime end) {
        log.debug("Getting call records between {} and {}", start, end);

        return callRecordRepository.findByCreatedAtBetween(start, end).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> getCallRecordsByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        log.debug("Getting call records between {} and {} with pageable: {}", start, end, pageable);

        return callRecordRepository.findByCreatedAtBetween(start, end, pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByClientIdAndCreatedAtBetween(String clientId, LocalDateTime start, LocalDateTime end) {
        log.debug("Getting call records by clientId: {} between {} and {}", clientId, start, end);

        return callRecordRepository.findByClientIdAndCreatedAtBetween(clientId, start, end).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByStatusCode(Integer statusCode) {
        log.debug("Getting call records by statusCode: {}", statusCode);

        return callRecordRepository.findByStatusCode(statusCode).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getCallRecordsByStatusCodeBetween(Integer minStatusCode, Integer maxStatusCode) {
        log.debug("Getting call records by statusCode between {} and {}", minStatusCode, maxStatusCode);

        return callRecordRepository.findByStatusCodeBetween(minStatusCode, maxStatusCode).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> searchCallRecordsByKeyword(String keyword) {
        log.debug("Searching call records by keyword: {}", keyword);

        if (!StringUtils.hasText(keyword)) {
            return getAllCallRecords();
        }

        return callRecordRepository.searchByKeyword(keyword).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CallRecordResponse> searchCallRecordsByKeyword(String keyword, Pageable pageable) {
        log.debug("Searching call records by keyword: {} with pageable: {}", keyword, pageable);

        if (!StringUtils.hasText(keyword)) {
            return getCallRecords(pageable);
        }

        return callRecordRepository.searchByKeyword(keyword, pageable)
                .map(CallRecordResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getRecentCallRecords(int limit) {
        log.debug("Getting recent call records with limit: {}", limit);

        Pageable pageable = PageRequest.of(0, limit);
        return callRecordRepository.findRecentRecords(pageable).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallRecordResponse> getRecentCallRecordsByClientId(String clientId, int limit) {
        log.debug("Getting recent call records for clientId: {} with limit: {}", clientId, limit);

        Pageable pageable = PageRequest.of(0, limit);
        return callRecordRepository.findRecentRecordsByClientId(clientId, pageable).stream()
                .map(CallRecordResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteCallRecord(String id) {
        log.info("Deleting call record with id: {}", id);

        if (!callRecordRepository.existsById(id)) {
            throw new IllegalArgumentException("调用记录不存在: " + id);
        }

        callRecordRepository.deleteById(id);
        log.info("Call record deleted with id: {}", id);
    }

    @Override
    @Transactional
    public void deleteCallRecords(List<String> ids) {
        log.info("Deleting call records: {}", ids);

        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<CallRecord> entities = callRecordRepository.findAllById(ids);
        if (!entities.isEmpty()) {
            callRecordRepository.deleteAll(entities);
            log.info("Deleted {} call records", entities.size());
        }
    }

    @Override
    @Transactional
    public void deleteCallRecordsByClientId(String clientId) {
        log.info("Deleting call records by clientId: {}", clientId);

        List<CallRecord> entities = callRecordRepository.findByClientId(clientId);
        if (!entities.isEmpty()) {
            callRecordRepository.deleteAll(entities);
            log.info("Deleted {} call records for clientId: {}", entities.size(), clientId);
        }
    }

    @Override
    @Transactional
    public void deleteCallRecordsBefore(LocalDateTime dateTime) {
        log.info("Deleting call records before: {}", dateTime);

        // 实现逻辑：查找指定时间之前的记录并删除
        // 这里简化实现，实际应该使用自定义查询
        List<CallRecord> allRecords = callRecordRepository.findAll();
        List<CallRecord> recordsToDelete = allRecords.stream()
                .filter(record -> record.getCreatedAt().isBefore(dateTime))
                .collect(Collectors.toList());

        if (!recordsToDelete.isEmpty()) {
            callRecordRepository.deleteAll(recordsToDelete);
            log.info("Deleted {} call records before {}", recordsToDelete.size(), dateTime);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countCallRecords() {
        return callRecordRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countCallRecordsByClientId(String clientId) {
        return callRecordRepository.countByClientId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countCallRecordsByClientIdAndStatus(String clientId, String status) {
        return callRecordRepository.countByClientIdAndStatus(clientId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSuccessCallRecords() {
        return callRecordRepository.countSuccess();
    }

    @Override
    @Transactional(readOnly = true)
    public long countFailureCallRecords() {
        return callRecordRepository.countFailure();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTimeoutCallRecords() {
        return callRecordRepository.countTimeout();
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageDuration() {
        return callRecordRepository.averageDuration();
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageDurationByClientId(String clientId) {
        return callRecordRepository.averageDurationByClientId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDailyCallStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Getting daily call statistics between {} and {}", startDate, endDate);

        List<Object[]> results = callRecordRepository.countCallsByDate(startDate, endDate);
        return results.stream()
                .map(row -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("date", row[0]);
                    stat.put("count", row[1]);
                    return stat;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCallRecordSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("total", countCallRecords());
        summary.put("success", countSuccessCallRecords());
        summary.put("failure", countFailureCallRecords());
        summary.put("timeout", countTimeoutCallRecords());

        Double avgDuration = getAverageDuration();
        summary.put("averageDuration", avgDuration != null ? avgDuration : 0);

        // 计算成功率
        long total = (long) summary.get("total");
        long success = (long) summary.get("success");
        double successRate = total > 0 ? (double) success / total * 100 : 0;
        summary.put("successRate", Math.round(successRate * 100) / 100.0);

        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCallRecordSummaryByClientId(String clientId) {
        Map<String, Object> summary = new HashMap<>();

        summary.put("clientId", clientId);
        summary.put("total", countCallRecordsByClientId(clientId));
        summary.put("success", countCallRecordsByClientIdAndStatus(clientId, "success"));
        summary.put("failure", countCallRecordsByClientIdAndStatus(clientId, "failure"));
        summary.put("timeout", countCallRecordsByClientIdAndStatus(clientId, "timeout"));

        Double avgDuration = getAverageDurationByClientId(clientId);
        summary.put("averageDuration", avgDuration != null ? avgDuration : 0);

        // 计算成功率
        long total = (long) summary.get("total");
        long success = (long) summary.get("success");
        double successRate = total > 0 ? (double) success / total * 100 : 0;
        summary.put("successRate", Math.round(successRate * 100) / 100.0);

        return summary;
    }

    @Override
    @Transactional
    public String exportCallRecords(List<String> ids) {
        log.info("Exporting call records: {}", ids);

        List<CallRecord> entities = callRecordRepository.findAllById(ids);
        if (entities.isEmpty()) {
            throw new IllegalArgumentException("未找到要导出的调用记录");
        }

        // TODO: 实现实际的导出逻辑，转换为JSON或其他格式
        return "导出功能待实现";
    }

    @Override
    @Transactional
    public CallRecordResponse retryCall(String callRecordId) {
        log.info("Retrying call record with id: {}", callRecordId);

        // TODO: 实现重试逻辑，调用CallExecutor.retryCall方法
        throw new UnsupportedOperationException("重试功能待实现");
    }
}