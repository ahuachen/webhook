package com.ynet.webhook.util;

import com.ynet.webhook.config.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.util.Base64Utils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 统一的认证处理器，支持多种认证方式
 *
 * 支持的认证类型：
 * 1. 签名认证 (SignatureAuthConfig) - HMAC-SHA256、MD5、SHA1等算法
 * 2. 基础认证 (BasicAuthConfig) - HTTP Basic Authentication
 * 3. OAuth2认证 (OAuth2Config) - OAuth 2.0授权框架
 *
 * 特性：
 * - 支持多态JSON解析，通过type字段自动识别认证类型
 * - 向后兼容旧版本的认证配置格式
 * - 灵活的签名位置配置（header或query参数）
 * - 支持自定义签名算法和脚本
 */
@Slf4j
public class AuthenticationHandler {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 解析认证配置
     */
    public static AuthenticationConfigWrapper parseConfig(String configJson) {
        if (configJson == null || configJson.trim().isEmpty()) {
            return null;
        }

        try {
            // 首先尝试使用新的多态解析
            return objectMapper.readValue(configJson, AuthenticationConfigWrapper.class);
        } catch (IOException e) {
            // 如果失败，尝试使用旧的解析方式
            log.debug("Failed to parse with new format, trying legacy format: {}", e.getMessage());
            try {
                AuthenticationConfig legacyConfig = AuthenticationUtil.parseConfig(configJson);
                if (legacyConfig != null) {
                    // 将旧的配置转换为新的SignatureAuthConfig
                    return convertLegacyToSignatureAuth(legacyConfig);
                }
            } catch (Exception legacyException) {
                log.debug("Legacy parsing also failed: {}", legacyException.getMessage());
            }

            // 如果两种方式都失败，抛出异常
            log.error("Failed to parse authentication config: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse authentication config", e);
        }
    }

    /**
     * 应用认证到请求头
     */
    public static Map<String, String> applyAuthentication(
        AuthenticationConfigWrapper config,
        Map<String, String> originalHeaders
    ) {
        if (config == null || !Boolean.TRUE.equals(config.getEnabled())) {
            return originalHeaders;
        }

        Map<String, String> newHeaders = new HashMap<>(originalHeaders);

        if (config instanceof BasicAuthConfig) {
            applyBasicAuth((BasicAuthConfig) config, newHeaders);
        } else if (config instanceof OAuth2Config) {
            applyOAuth2((OAuth2Config) config, newHeaders);
        } else if (config instanceof SignatureAuthConfig) {
            // 对于签名认证，仍然使用原有的AuthenticationUtil
            SignatureAuthConfig sigConfig = (SignatureAuthConfig) config;
            AuthenticationConfig legacyConfig = convertToLegacyConfig(sigConfig);
            Map<String, String> params = new HashMap<>();
            AuthenticationUtil.AuthenticationResult result = AuthenticationUtil.applyAuthentication(
                legacyConfig, newHeaders, params, new HashMap<>()
            );
            return result.getHeaders();
        }

        return newHeaders;
    }

    /**
     * 应用Basic Auth认证
     */
    private static void applyBasicAuth(BasicAuthConfig config, Map<String, String> headers) {
        String credentials = config.getUsername() + ":" + config.getPassword();
        String encodedCredentials = Base64Utils.encodeToString(credentials.getBytes());
        headers.put(HttpHeaders.AUTHORIZATION, "Basic " + encodedCredentials);
    }

    /**
     * 应用OAuth2认证
     */
    private static void applyOAuth2(OAuth2Config config, Map<String, String> headers) {
        // 检查token是否过期
        if (config.getAccessToken() == null || isTokenExpired(config)) {
            // 刷新token
            refreshToken(config);
        }

        if (config.getAccessToken() != null) {
            headers.put(HttpHeaders.AUTHORIZATION,
                config.getTokenType() + " " + config.getAccessToken());
        }
    }

    /**
     * 检查token是否过期
     */
    private static boolean isTokenExpired(OAuth2Config config) {
        return config.getExpiresAt() != null &&
               System.currentTimeMillis() >= config.getExpiresAt();
    }

    /**
     * 刷新OAuth2 token
     */
    private static void refreshToken(OAuth2Config config) {
        try {
            // 构建请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("grant_type", config.getGrantType());
            formData.add("client_id", config.getClientId());
            formData.add("client_secret", config.getClientSecret());
            if (config.getScope() != null && !config.getScope().isEmpty()) {
                formData.add("scope", config.getScope());
            }

            // 构建表单数据
            StringBuilder formBody = new StringBuilder();
            for (Map.Entry<String, String> entry : formData.toSingleValueMap().entrySet()) {
                if (formBody.length() > 0) {
                    formBody.append("&");
                }
                formBody.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                        .append("=")
                        .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            }

            URL url = new URL(config.getTokenUrl());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded");
            conn.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            // 发送请求体
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = formBody.toString().getBytes("UTF-8");
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 读取响应
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    // TODO: 解析JSON获取access_token和expires_in
                    log.debug("OAuth2 token refreshed successfully: {}", response.toString());
                }
            } else {
                log.error("Failed to refresh OAuth2 token: {}", responseCode);
            }
        } catch (Exception e) {
            log.error("Error refreshing OAuth2 token", e);
        }
    }

    /**
     * 将旧的AuthenticationConfig转换为新的SignatureAuthConfig格式
     */
    private static SignatureAuthConfig convertLegacyToSignatureAuth(AuthenticationConfig legacyConfig) {
        SignatureAuthConfig newConfig = new SignatureAuthConfig();
        newConfig.setType("signature");
        newConfig.setEnabled(legacyConfig.getEnabled());
        newConfig.setAlgorithm(legacyConfig.getAlgorithm());
        newConfig.setSecret(legacyConfig.getSecret());
        newConfig.setSignaturePosition(legacyConfig.getSignaturePosition());
        newConfig.setSignatureKey(legacyConfig.getSignatureKey());
        newConfig.setCustomScript(legacyConfig.getCustomScript());
        newConfig.setDataSource(legacyConfig.getDataSource());
        newConfig.setIncludeTimestamp(legacyConfig.getIncludeTimestamp());
        newConfig.setIncludeNonce(legacyConfig.getIncludeNonce());
        newConfig.setHeaderWhitelist(legacyConfig.getHeaderWhitelist());
        newConfig.setParamWhitelist(legacyConfig.getParamWhitelist());
        return newConfig;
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