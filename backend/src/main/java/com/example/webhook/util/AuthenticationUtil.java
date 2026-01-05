package com.example.webhook.util;

import com.example.webhook.config.AuthenticationConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * 认证工具类，处理认证配置解析和签名应用
 */
@Slf4j
public class AuthenticationUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 从JSON字符串解析认证配置
     * @param configJson 认证配置JSON字符串
     * @return AuthenticationConfig对象
     */
    public static AuthenticationConfig parseConfig(String configJson) {
        if (configJson == null || configJson.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(
                configJson,
                AuthenticationConfig.class
            );
        } catch (Exception e) {
            log.error(
                "Failed to parse authentication config: {}",
                e.getMessage(),
                e
            );
            throw new RuntimeException(
                "Failed to parse authentication config",
                e
            );
        }
    }

    /**
     * 应用认证到请求头或查询参数
     * @param config 认证配置
     * @param originalHeaders 原始请求头
     * @param originalParams 原始请求参数
     * @param context 上下文数据（用于签名计算）
     * @return 包含认证信息的请求头和参数
     */
    public static AuthenticationResult applyAuthentication(
        AuthenticationConfig config,
        Map<String, String> originalHeaders,
        Map<String, String> originalParams,
        Map<String, Object> context
    ) {
        if (config == null || !Boolean.TRUE.equals(config.getEnabled())) {
            return new AuthenticationResult(originalHeaders, originalParams);
        }

        // 计算签名
        String signature = calculateSignature(config, context);

        // 根据配置决定签名位置
        if ("header".equalsIgnoreCase(config.getSignaturePosition())) {
            // 将签名添加到请求头
            Map<String, String> newHeaders = new HashMap<>(originalHeaders);
            newHeaders.put(config.getSignatureKey(), signature);
            return new AuthenticationResult(newHeaders, originalParams);
        } else if ("query".equalsIgnoreCase(config.getSignaturePosition())) {
            // 将签名添加到查询参数
            Map<String, String> newParams = new HashMap<>(originalParams);
            newParams.put(config.getSignatureKey(), signature);
            return new AuthenticationResult(originalHeaders, newParams);
        } else {
            // 默认添加到请求头
            Map<String, String> newHeaders = new HashMap<>(originalHeaders);
            newHeaders.put(config.getSignatureKey(), signature);
            return new AuthenticationResult(newHeaders, originalParams);
        }
    }

    /**
     * 应用认证到请求头或查询参数（支持body签名）
     * @param config 认证配置
     * @param originalHeaders 原始请求头
     * @param originalParams 原始请求参数
     * @param requestBody 请求体内容
     * @param context 上下文数据（用于签名计算）
     * @return 包含认证信息的请求头和参数
     */
    public static AuthenticationResult applyAuthentication(
        AuthenticationConfig config,
        Map<String, String> originalHeaders,
        Map<String, String> originalParams,
        String requestBody,
        Map<String, Object> context
    ) {
        if (config == null || !Boolean.TRUE.equals(config.getEnabled())) {
            return new AuthenticationResult(originalHeaders, originalParams);
        }

        // 将body添加到context中，用于签名计算
        Map<String, Object> signContext = new HashMap<>(context);
        if (requestBody != null) {
            signContext.put("body", requestBody);
        }

        // 计算签名
        String signature = calculateSignature(config, signContext);

        // 根据配置决定签名位置
        if ("header".equalsIgnoreCase(config.getSignaturePosition())) {
            // 将签名添加到请求头
            Map<String, String> newHeaders = new HashMap<>(originalHeaders);
            newHeaders.put(config.getSignatureKey(), signature);
            return new AuthenticationResult(newHeaders, originalParams);
        } else if ("query".equalsIgnoreCase(config.getSignaturePosition())) {
            // 将签名添加到查询参数
            Map<String, String> newParams = new HashMap<>(originalParams);
            newParams.put(config.getSignatureKey(), signature);
            return new AuthenticationResult(originalHeaders, newParams);
        } else {
            // 默认添加到请求头
            Map<String, String> newHeaders = new HashMap<>(originalHeaders);
            newHeaders.put(config.getSignatureKey(), signature);
            return new AuthenticationResult(newHeaders, originalParams);
        }
    }

    /**
     * 根据配置计算签名
     * @param config 认证配置
     * @param context 上下文数据
     * @return 计算出的签名
     */
    private static String calculateSignature(
        AuthenticationConfig config,
        Map<String, Object> context
    ) {
        // 构建用于签名计算的数据字符串
        String dataToSign = buildDataToSign(config, context);

        // 使用指定算法计算签名
        return SignatureUtil.generateSignature(
            config.getAlgorithm(),
            dataToSign,
            config.getSecret(),
            config.getCustomScript()
        );
    }

    /**
     * 构建用于签名计算的数据
     * @param config 认证配置
     * @param context 上下文数据
     * @return 用于签名的数据字符串
     */
    private static String buildDataToSign(
        AuthenticationConfig config,
        Map<String, Object> context
    ) {
        // 首先检查是否有body内容
        String body = (String) context.get("body");
        if (body != null && !body.trim().isEmpty()) {
            // 如果有body内容，优先使用body进行签名
            log.info("使用body内容进行签名: {}", body);
            return body;
        }

        // 默认使用时间戳作为基础数据
        String dataSource = config.getDataSource();
        if (dataSource == null || dataSource.trim().isEmpty()) {
            // 如果没有指定数据源，则使用时间戳
            String timestamp = String.valueOf(System.currentTimeMillis());
            log.debug("使用默认时间戳进行签名: {}", timestamp);
            return timestamp;
        }

        // 如果数据源包含变量占位符，替换为实际值
        String result = dataSource;
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            String value = entry.getValue() != null
                ? entry.getValue().toString()
                : "";
            result = result.replace(placeholder, value);
        }

        // 如果仍有未替换的占位符（如 {timestamp}），替换为实际值
        result = result.replace(
            "{timestamp}",
            String.valueOf(System.currentTimeMillis())
        );
        result = result.replace(
            "{nonce}",
            java.util.UUID.randomUUID().toString().replace("-", "")
        );

        log.info("构建签名数据 - dataSource: {}, result: {}", dataSource, result);
        return result;
    }

    /**
     * 认证结果类，包含更新后的请求头和参数
     */
    public static class AuthenticationResult {

        private final Map<String, String> headers;
        private final Map<String, String> params;

        public AuthenticationResult(
            Map<String, String> headers,
            Map<String, String> params
        ) {
            this.headers = headers;
            this.params = params;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public Map<String, String> getParams() {
            return params;
        }
    }
}
