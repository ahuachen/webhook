package com.example.webhook.engine;

import com.example.webhook.dto.CallRequest;
import com.example.webhook.dto.CallResponse;
import com.example.webhook.model.CallRecord;
import com.example.webhook.model.WebhookClient;

/**
 * Webhook调用执行器接口
 * 负责执行Webhook调用，支持同步和异步执行
 */
public interface CallExecutor {

    /**
     * 执行Webhook调用
     *
     * @param webhookClient Webhook客户端配置
     * @param callRequest   调用请求，包含上下文变量等
     * @return 调用响应
     */
    CallResponse execute(WebhookClient webhookClient, CallRequest callRequest);

    /**
     * 执行同步Webhook调用
     *
     * @param webhookClient Webhook客户端配置
     * @param callRequest   调用请求，包含上下文变量等
     * @return 调用响应
     */
    CallResponse executeSync(WebhookClient webhookClient, CallRequest callRequest);

    /**
     * 执行异步Webhook调用
     *
     * @param webhookClient Webhook客户端配置
     * @param callRequest   调用请求，包含上下文变量等
     * @return 调用响应（立即返回，包含调用记录ID）
     */
    CallResponse executeAsync(WebhookClient webhookClient, CallRequest callRequest);

    /**
     * 获取异步调用结果
     *
     * @param callRecordId 调用记录ID
     * @return 调用响应
     */
    CallResponse getAsyncResult(String callRecordId);

    /**
     * 重试失败的调用
     *
     * @param callRecordId 调用记录ID
     * @return 重试结果
     */
    CallResponse retryCall(String callRecordId);

    /**
     * 取消待处理的异步调用
     *
     * @param callRecordId 调用记录ID
     * @return 是否取消成功
     */
    boolean cancelAsyncCall(String callRecordId);

    /**
     * 验证Webhook客户端配置
     *
     * @param webhookClient Webhook客户端配置
     * @return 验证结果，包含错误信息列表
     */
    ValidationResult validateClient(WebhookClient webhookClient);

    /**
     * 测试Webhook客户端配置
     *
     * @param webhookClient Webhook客户端配置
     * @param testData      测试数据
     * @return 测试结果
     */
    Object testClient(WebhookClient webhookClient, Object testData);

    /**
     * 验证结果类
     */
    class ValidationResult {
        private final boolean valid;
        private final String message;
        private final java.util.List<String> errors;

        public ValidationResult(boolean valid, String message, java.util.List<String> errors) {
            this.valid = valid;
            this.message = message;
            this.errors = errors;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public java.util.List<String> getErrors() {
            return errors;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, "验证通过", java.util.Collections.emptyList());
        }

        public static ValidationResult failure(String message) {
            return new ValidationResult(false, message, java.util.Collections.singletonList(message));
        }

        public static ValidationResult failure(java.util.List<String> errors) {
            return new ValidationResult(false, "验证失败: " + String.join(", ", errors), errors);
        }
    }
}