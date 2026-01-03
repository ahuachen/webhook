package com.example.webhook.util;

import com.example.webhook.config.AuthenticationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 认证工具类测试
 */
class AuthenticationUtilTest {

    @Test
    @DisplayName("测试解析认证配置")
    void testParseConfig() {
        String configJson = "{\n" +
                "  \"enabled\": true,\n" +
                "  \"authType\": \"signature\",\n" +
                "  \"algorithm\": \"md5_32\",\n" +
                "  \"secret\": \"testsecret\",\n" +
                "  \"signaturePosition\": \"header\",\n" +
                "  \"signatureKey\": \"X-Signature\",\n" +
                "  \"dataSource\": \"{timestamp}\"\n" +
                "}";
        
        AuthenticationConfig config = AuthenticationUtil.parseConfig(configJson);
        
        assertNotNull(config);
        assertTrue(config.getEnabled());
        assertEquals("signature", config.getAuthType());
        assertEquals("md5_32", config.getAlgorithm());
        assertEquals("testsecret", config.getSecret());
        assertEquals("header", config.getSignaturePosition());
        assertEquals("X-Signature", config.getSignatureKey());
        assertEquals("{timestamp}", config.getDataSource());
    }

    @Test
    @DisplayName("测试解析空配置返回null")
    void testParseEmptyConfig() {
        AuthenticationConfig config = AuthenticationUtil.parseConfig(null);
        assertNull(config);
        
        config = AuthenticationUtil.parseConfig("");
        assertNull(config);
        
        config = AuthenticationUtil.parseConfig("   ");
        assertNull(config);
    }

    @Test
    @DisplayName("测试应用认证到请求头")
    void testApplyAuthenticationToHeader() {
        String configJson = "{\n" +
                "  \"enabled\": true,\n" +
                "  \"authType\": \"signature\",\n" +
                "  \"algorithm\": \"md5_32\",\n" +
                "  \"secret\": \"testsecret\",\n" +
                "  \"signaturePosition\": \"header\",\n" +
                "  \"signatureKey\": \"X-Signature\",\n" +
                "  \"dataSource\": \"helloworld\"\n" +
                "}";
        
        AuthenticationConfig config = AuthenticationUtil.parseConfig(configJson);
        
        Map<String, String> originalHeaders = new HashMap<>();
        originalHeaders.put("Content-Type", "application/json");
        
        Map<String, String> originalParams = new HashMap<>();
        originalParams.put("param1", "value1");
        
        Map<String, Object> context = new HashMap<>();
        
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(config, originalHeaders, originalParams, context);
        
        // 检查头部是否添加了签名
        assertTrue(result.getHeaders().containsKey("X-Signature"));
        assertEquals("fc5e038d38a57032085441e7fe7010b0", result.getHeaders().get("X-Signature")); // MD5 of "helloworld"
        
        // 检查参数没有变化
        assertEquals(originalParams, result.getParams());
    }

    @Test
    @DisplayName("测试应用认证到查询参数")
    void testApplyAuthenticationToQueryParams() {
        String configJson = "{\n" +
                "  \"enabled\": true,\n" +
                "  \"authType\": \"signature\",\n" +
                "  \"algorithm\": \"md5_32\",\n" +
                "  \"secret\": \"testsecret\",\n" +
                "  \"signaturePosition\": \"query\",\n" +
                "  \"signatureKey\": \"signature\",\n" +
                "  \"dataSource\": \"helloworld\"\n" +
                "}";
        
        AuthenticationConfig config = AuthenticationUtil.parseConfig(configJson);
        
        Map<String, String> originalHeaders = new HashMap<>();
        originalHeaders.put("Content-Type", "application/json");
        
        Map<String, String> originalParams = new HashMap<>();
        originalParams.put("param1", "value1");
        
        Map<String, Object> context = new HashMap<>();
        
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(config, originalHeaders, originalParams, context);
        
        // 检查参数是否添加了签名
        assertTrue(result.getParams().containsKey("signature"));
        assertEquals("fc5e038d38a57032085441e7fe7010b0", result.getParams().get("signature")); // MD5 of "helloworld"
        
        // 检查头部没有变化
        assertEquals(originalHeaders, result.getHeaders());
    }

    @Test
    @DisplayName("测试未启用认证时返回原始数据")
    void testAuthenticationDisabled() {
        String configJson = "{\n" +
                "  \"enabled\": false,\n" +
                "  \"authType\": \"signature\",\n" +
                "  \"algorithm\": \"md5_32\",\n" +
                "  \"secret\": \"testsecret\",\n" +
                "  \"signaturePosition\": \"header\",\n" +
                "  \"signatureKey\": \"X-Signature\",\n" +
                "  \"dataSource\": \"helloworld\"\n" +
                "}";
        
        AuthenticationConfig config = AuthenticationUtil.parseConfig(configJson);
        
        Map<String, String> originalHeaders = new HashMap<>();
        originalHeaders.put("Content-Type", "application/json");
        
        Map<String, String> originalParams = new HashMap<>();
        originalParams.put("param1", "value1");
        
        Map<String, Object> context = new HashMap<>();
        
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(config, originalHeaders, originalParams, context);
        
        // 检查返回的应该是原始数据
        assertEquals(originalHeaders, result.getHeaders());
        assertEquals(originalParams, result.getParams());
    }

    @Test
    @DisplayName("测试解析无效JSON抛出异常")
    void testParseInvalidJson() {
        assertThrows(RuntimeException.class, () -> {
            AuthenticationUtil.parseConfig("{invalid json}");
        });
    }
}