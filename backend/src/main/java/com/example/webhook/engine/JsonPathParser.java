package com.example.webhook.engine;

import com.example.webhook.dto.WebhookClientCreateRequest;
import com.example.webhook.dto.WebhookClientResponse;

import java.util.List;
import java.util.Map;

/**
 * JSON Path解析器接口
 * 用于解析HTTP响应数据，根据配置的JSON Path规则提取数据
 */
public interface JsonPathParser {

    /**
     * 解析JSON响应数据
     *
     * @param jsonResponse JSON格式的响应数据
     * @param parsingRules 解析规则列表
     * @return 解析后的数据Map，key为字段名称，value为解析结果
     */
    Map<String, Object> parseResponse(String jsonResponse, List<WebhookClientResponse.ParsingRule> parsingRules);

    /**
     * 解析JSON响应数据（使用创建请求中的解析规则）
     *
     * @param jsonResponse JSON格式的响应数据
     * @param parsingRules 解析规则列表（来自创建请求）
     * @return 解析后的数据Map，key为字段名称，value为解析结果
     */
    Map<String, Object> parseResponseFromCreateRequest(String jsonResponse, List<WebhookClientCreateRequest.ParsingRule> parsingRules);

    /**
     * 验证JSON Path表达式
     *
     * @param jsonPath JSON Path表达式
     * @return 如果表达式有效返回true，否则返回false
     */
    boolean validateJsonPath(String jsonPath);

    /**
     * 提取JSON Path表达式对应的值
     *
     * @param jsonResponse JSON格式的响应数据
     * @param jsonPath     JSON Path表达式
     * @return 提取的值，如果未找到返回null
     */
    Object extractValue(String jsonResponse, String jsonPath);

    /**
     * 提取JSON Path表达式对应的值，支持类型转换
     *
     * @param jsonResponse JSON格式的响应数据
     * @param jsonPath     JSON Path表达式
     * @param targetType   目标类型：string, number, boolean, object, array
     * @return 转换后的值，如果未找到或转换失败返回null
     */
    Object extractValue(String jsonResponse, String jsonPath, String targetType);

    /**
     * 提取JSON Path表达式对应的值，支持默认值
     *
     * @param jsonResponse JSON格式的响应数据
     * @param jsonPath     JSON Path表达式
     * @param targetType   目标类型
     * @param defaultValue 默认值
     * @return 转换后的值，如果未找到或转换失败返回默认值
     */
    Object extractValue(String jsonResponse, String jsonPath, String targetType, String defaultValue);
}