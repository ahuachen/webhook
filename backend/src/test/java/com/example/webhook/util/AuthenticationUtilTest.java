package com.example.webhook.util;

import com.example.webhook.config.AuthenticationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

public class AuthenticationUtilTest {

    private AuthenticationConfig config;
    private Map<String, String> headers;
    private Map<String, String> params;
    private Map<String, Object> context;

    @BeforeEach
    void setUp() {
        config = new AuthenticationConfig();
        config.setEnabled(true);
        config.setSignaturePosition("header");
        config.setSignatureKey("X-Signature");
        config.setAlgorithm("hmac-sha256");
        config.setSecret("test-secret");
        config.setDataSource("{timestamp}");

        headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        
        params = new HashMap<>();
        params.put("param1", "value1");
        
        context = new HashMap<>();
        context.put("timestamp", String.valueOf(System.currentTimeMillis()));
    }

    @Test
    void testParseConfig() {
        String json = "{\"enabled\": true, \"signaturePosition\": \"header\", \"signatureKey\": \"X-Signature\"}";
        AuthenticationConfig parsedConfig = AuthenticationUtil.parseConfig(json);
        
        assertNotNull(parsedConfig);
        assertTrue(parsedConfig.getEnabled());
        assertEquals("header", parsedConfig.getSignaturePosition());
        assertEquals("X-Signature", parsedConfig.getSignatureKey());
    }

    @Test
    void testApplyAuthenticationToHeader() {
        config.setSignaturePosition("header");
        
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(config, headers, params, context);
        
        assertNotNull(result.getHeaders().get("X-Signature"));
        assertEquals(headers.get("Content-Type"), result.getHeaders().get("Content-Type"));
        assertEquals(params, result.getParams());
    }

    @Test
    void testApplyAuthenticationToQuery() {
        config.setSignaturePosition("query");
        
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(config, headers, params, context);
        
        assertNotNull(result.getParams().get("X-Signature"));
        assertEquals(headers, result.getHeaders());
        assertEquals(params.get("param1"), result.getParams().get("param1"));
    }

    @Test
    void testApplyAuthenticationDisabled() {
        config.setEnabled(false);
        
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(config, headers, params, context);
        
        assertEquals(headers, result.getHeaders());
        assertEquals(params, result.getParams());
    }

    @Test
    void testNullConfig() {
        AuthenticationUtil.AuthenticationResult result = 
            AuthenticationUtil.applyAuthentication(null, headers, params, context);
        
        assertEquals(headers, result.getHeaders());
        assertEquals(params, result.getParams());
    }
}