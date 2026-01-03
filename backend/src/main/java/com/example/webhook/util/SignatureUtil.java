package com.example.webhook.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Map;

/**
 * 签名工具类，提供多种加密算法支持
 */
public class SignatureUtil {
    
    /**
     * MD5 32位加密
     * @param data 待加密字符串
     * @return MD5加密结果（32位小写）
     */
    public static String md5_32(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }
    
    /**
     * SHA-1加密
     * @param data 待加密字符串
     * @return SHA-1加密结果
     */
    public static String sha1(String data) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] hash = sha1.digest(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not available", e);
        }
    }
    
    /**
     * SHA-256加密
     * @param data 待加密字符串
     * @return SHA-256加密结果
     */
    public static String sha256(String data) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
    
    /**
     * HMAC-SHA256加密
     * @param data 待加密字符串
     * @param secret 密钥
     * @return HMAC-SHA256加密结果
     */
    public static String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256 algorithm not available", e);
        }
    }
    
    /**
     * 使用自定义JavaScript脚本加密
     * @param data 待加密字符串
     * @param script JavaScript加密脚本
     * @return 加密结果
     */
    public static String customJavaScript(String data, String script) {
        // 使用 Nashorn JavaScript 引擎执行自定义脚本
        // 注意：Nashorn 在 Java 11+ 中已弃用，但在 Java 8 中可用
        try {
            javax.script.ScriptEngine engine = new javax.script.ScriptEngineManager().getEngineByName("nashorn");
            engine.put("data", data);
            engine.put("input", data); // 保持向后兼容
            
            // 将输入数据作为变量提供给脚本
            String fullScript = "function encrypt(input, data) { " + script + " } encrypt(input, data);";
            Object result = engine.eval(fullScript);
            
            return result != null ? result.toString() : null;
        } catch (Exception e) {
            throw new RuntimeException("JavaScript encryption failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * 生成签名字符串，用于多种算法的通用处理
     * @param algorithm 算法类型
     * @param data 待加密字符串
     * @param secret 密钥（仅在需要时使用）
     * @param customScript 自定义脚本（仅在需要时使用）
     * @return 签名结果
     */
    public static String generateSignature(String algorithm, String data, String secret, String customScript) {
        switch (algorithm.toLowerCase()) {
            case "md5_32":
                return md5_32(data);
            case "sha-1":
            case "sha1":
                return sha1(data);
            case "sha-256":
            case "sha256":
                return sha256(data);
            case "hmac-sha256":
            case "hmacsha256":
                if (secret == null || secret.isEmpty()) {
                    throw new IllegalArgumentException("HMAC-SHA256算法需要提供密钥");
                }
                return hmacSha256(data, secret);
            case "javascript":
            case "custom":
                if (customScript == null || customScript.isEmpty()) {
                    throw new IllegalArgumentException("JavaScript算法需要提供自定义脚本");
                }
                return customJavaScript(data, customScript);
            default:
                throw new IllegalArgumentException("不支持的加密算法: " + algorithm);
        }
    }
}