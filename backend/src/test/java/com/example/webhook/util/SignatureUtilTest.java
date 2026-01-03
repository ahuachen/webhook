package com.example.webhook.util;

import com.example.webhook.config.AuthenticationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 签名工具类测试
 */
class SignatureUtilTest {

    @Test
    @DisplayName("测试MD5_32加密算法")
    void testMd5_32() {
        String input = "hello world";
        String expected = "5eb63bbbe01eeed093cb22bb8f5acdc3"; // MD5 of "hello world"
        String result = SignatureUtil.md5_32(input);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("测试SHA-1加密算法")
    void testSha1() {
        String input = "hello world";
        String expected = "2aae6c35c94fcfb415dbe95f408b9ce91ee846ed";
        String result = SignatureUtil.sha1(input);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("测试SHA-256加密算法")
    void testSha256() {
        String input = "hello world";
        String expected = "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9";
        String result = SignatureUtil.sha256(input);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("测试HMAC-SHA256加密算法")
    void testHmacSha256() {
        String input = "hello world";
        String secret = "mysecret";
        String expected = "5dc9f8d0806f528337ec17cfa299ccac8b5b5eedf6e8a8926aabeccc0233870d"; // HMAC-SHA256 of "hello world" with key "mysecret"
        String result = SignatureUtil.hmacSha256(input, secret);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("测试自定义JavaScript加密")
    void testCustomJavaScript() {
        String input = "hello";
        String script = "return input + '_encrypted';"; // 简单的追加操作
        String expected = "hello_encrypted";
        String result = SignatureUtil.customJavaScript(input, script);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("测试生成签名方法")
    void testGenerateSignature() {
        String data = "test data";
        
        // 测试MD5
        String md5Result = SignatureUtil.generateSignature("md5_32", data, null, null);
        assertEquals(SignatureUtil.md5_32(data), md5Result);
        
        // 测试SHA-1
        String sha1Result = SignatureUtil.generateSignature("sha-1", data, null, null);
        assertEquals(SignatureUtil.sha1(data), sha1Result);
        
        // 测试SHA-256
        String sha256Result = SignatureUtil.generateSignature("sha-256", data, null, null);
        assertEquals(SignatureUtil.sha256(data), sha256Result);
        
        // 测试HMAC-SHA256
        String secret = "mysecret";
        String hmacResult = SignatureUtil.generateSignature("hmac-sha256", data, secret, null);
        assertEquals(SignatureUtil.hmacSha256(data, secret), hmacResult);
        
        // 测试JavaScript
        String script = "return input.toUpperCase();";
        String jsResult = SignatureUtil.generateSignature("javascript", data, null, script);
        assertEquals(data.toUpperCase(), jsResult);
    }

    @Test
    @DisplayName("测试不支持的算法抛出异常")
    void testUnsupportedAlgorithm() {
        assertThrows(IllegalArgumentException.class, () -> {
            SignatureUtil.generateSignature("unsupported_algorithm", "data", null, null);
        });
    }
}