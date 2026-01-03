package com.example.webhook.engine.impl;

import com.example.webhook.dto.WebhookClientCreateRequest;
import com.example.webhook.dto.WebhookClientResponse;
import com.example.webhook.engine.JsonPathParser;
import com.jayway.jsonpath.*;
import com.jayway.jsonpath.spi.json.JacksonJsonProvider;
import com.jayway.jsonpath.spi.mapper.JacksonMappingProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 默认JSON Path解析器实现
 * 使用JsonPath库解析JSON响应数据
 */
@Slf4j
@Component
public class DefaultJsonPathParser implements JsonPathParser {

    private static final Configuration JSON_PATH_CONFIG = Configuration.builder()
            .jsonProvider(new JacksonJsonProvider())
            .mappingProvider(new JacksonMappingProvider())
            .build();

    private static final Set<String> SUPPORTED_TYPES = new HashSet<>(Arrays.asList("string", "number", "boolean", "object", "array"));

    @Override
    public Map<String, Object> parseResponse(String jsonResponse, List<WebhookClientResponse.ParsingRule> parsingRules) {
        Map<String, Object> result = new HashMap<>();
        if (!StringUtils.hasText(jsonResponse) || parsingRules == null || parsingRules.isEmpty()) {
            return result;
        }

        try {
            DocumentContext documentContext = JsonPath.using(JSON_PATH_CONFIG).parse(jsonResponse);

            for (WebhookClientResponse.ParsingRule rule : parsingRules) {
                try {
                    Object value = extractValueWithRule(documentContext, rule);
                    result.put(rule.getName(), value);
                } catch (Exception e) {
                    log.warn("Failed to parse rule '{}' with path '{}': {}", rule.getName(), rule.getPath(), e.getMessage());
                    // 如果有默认值，使用默认值
                    if (StringUtils.hasText(rule.getDefaultValue())) {
                        result.put(rule.getName(), convertToTargetType(rule.getDefaultValue(), rule.getType()));
                    }
                }
            }

            return result;
        } catch (Exception e) {
            log.error("Error parsing JSON response: {}", e.getMessage(), e);
            return result;
        }
    }

    @Override
    public Map<String, Object> parseResponseFromCreateRequest(String jsonResponse, List<WebhookClientCreateRequest.ParsingRule> parsingRules) {
        Map<String, Object> result = new HashMap<>();
        if (!StringUtils.hasText(jsonResponse) || parsingRules == null || parsingRules.isEmpty()) {
            return result;
        }

        try {
            DocumentContext documentContext = JsonPath.using(JSON_PATH_CONFIG).parse(jsonResponse);

            for (WebhookClientCreateRequest.ParsingRule rule : parsingRules) {
                try {
                    Object value = extractValueWithRule(documentContext, rule);
                    result.put(rule.getName(), value);
                } catch (Exception e) {
                    log.warn("Failed to parse rule '{}' with path '{}': {}", rule.getName(), rule.getPath(), e.getMessage());
                    // 如果有默认值，使用默认值
                    if (StringUtils.hasText(rule.getDefaultValue())) {
                        result.put(rule.getName(), convertToTargetType(rule.getDefaultValue(), rule.getType()));
                    }
                }
            }

            return result;
        } catch (Exception e) {
            log.error("Error parsing JSON response: {}", e.getMessage(), e);
            return result;
        }
    }

    @Override
    public boolean validateJsonPath(String jsonPath) {
        if (!StringUtils.hasText(jsonPath)) {
            return false;
        }

        try {
            // 尝试编译JSON Path表达式来验证
            JsonPath.compile(jsonPath);
            return true;
        } catch (Exception e) {
            log.debug("Invalid JSON Path expression '{}': {}", jsonPath, e.getMessage());
            return false;
        }
    }

    @Override
    public Object extractValue(String jsonResponse, String jsonPath) {
        return extractValue(jsonResponse, jsonPath, null, null);
    }

    @Override
    public Object extractValue(String jsonResponse, String jsonPath, String targetType) {
        return extractValue(jsonResponse, jsonPath, targetType, null);
    }

    @Override
    public Object extractValue(String jsonResponse, String jsonPath, String targetType, String defaultValue) {
        if (!StringUtils.hasText(jsonResponse) || !StringUtils.hasText(jsonPath)) {
            return defaultValue != null ? convertToTargetType(defaultValue, targetType) : null;
        }

        try {
            DocumentContext documentContext = JsonPath.using(JSON_PATH_CONFIG).parse(jsonResponse);
            Object rawValue = documentContext.read(jsonPath);

            // 处理未找到的情况
            if (rawValue == null) {
                return defaultValue != null ? convertToTargetType(defaultValue, targetType) : null;
            }

            // 如果指定了目标类型，进行类型转换
            if (StringUtils.hasText(targetType)) {
                return convertToTargetType(rawValue, targetType);
            }

            return rawValue;
        } catch (PathNotFoundException e) {
            log.debug("JSON Path '{}' not found in response: {}", jsonPath, e.getMessage());
            return defaultValue != null ? convertToTargetType(defaultValue, targetType) : null;
        } catch (Exception e) {
            log.error("Error extracting value with JSON Path '{}': {}", jsonPath, e.getMessage(), e);
            return defaultValue != null ? convertToTargetType(defaultValue, targetType) : null;
        }
    }

    /**
     * 使用解析规则从DocumentContext提取值
     */
    private Object extractValueWithRule(DocumentContext documentContext, WebhookClientResponse.ParsingRule rule) {
        try {
            Object rawValue = documentContext.read(rule.getPath());

            // 处理未找到的情况
            if (rawValue == null) {
                if (StringUtils.hasText(rule.getDefaultValue())) {
                    return convertToTargetType(rule.getDefaultValue(), rule.getType());
                }
                return null;
            }

            // 转换为目标类型
            return convertToTargetType(rawValue, rule.getType());
        } catch (PathNotFoundException e) {
            log.debug("JSON Path '{}' not found for rule '{}'", rule.getPath(), rule.getName());
            if (StringUtils.hasText(rule.getDefaultValue())) {
                return convertToTargetType(rule.getDefaultValue(), rule.getType());
            }
            return null;
        }
    }

    /**
     * 使用解析规则从DocumentContext提取值
     */
    private Object extractValueWithRule(DocumentContext documentContext, WebhookClientCreateRequest.ParsingRule rule) {
        try {
            Object rawValue = documentContext.read(rule.getPath());

            // 处理未找到的情况
            if (rawValue == null) {
                if (StringUtils.hasText(rule.getDefaultValue())) {
                    return convertToTargetType(rule.getDefaultValue(), rule.getType());
                }
                return null;
            }

            // 转换为目标类型
            return convertToTargetType(rawValue, rule.getType());
        } catch (PathNotFoundException e) {
            log.debug("JSON Path '{}' not found for rule '{}'", rule.getPath(), rule.getName());
            if (StringUtils.hasText(rule.getDefaultValue())) {
                return convertToTargetType(rule.getDefaultValue(), rule.getType());
            }
            return null;
        }
    }

    /**
     * 将原始值转换为目标类型
     */
    private Object convertToTargetType(Object rawValue, String targetType) {
        if (rawValue == null || targetType == null) {
            return rawValue;
        }

        try {
            switch (targetType.toLowerCase()) {
                case "string":
                    return rawValue.toString();
                case "number":
                    if (rawValue instanceof Number) {
                        return rawValue;
                    } else if (rawValue instanceof String) {
                        try {
                            return new BigDecimal((String) rawValue);
                        } catch (NumberFormatException e) {
                            // 尝试解析为整数
                            try {
                                return Integer.parseInt((String) rawValue);
                            } catch (NumberFormatException e2) {
                                return Double.parseDouble((String) rawValue);
                            }
                        }
                    }
                    return 0;
                case "boolean":
                    if (rawValue instanceof Boolean) {
                        return rawValue;
                    } else if (rawValue instanceof String) {
                        String str = ((String) rawValue).toLowerCase();
                        return "true".equals(str) || "1".equals(str) || "yes".equals(str) || "on".equals(str);
                    } else if (rawValue instanceof Number) {
                        return ((Number) rawValue).intValue() != 0;
                    }
                    return false;
                case "object":
                    if (rawValue instanceof Map) {
                        return rawValue;
                    }
                    // 如果不是Map，尝试解析为Map
                    try {
                        return JsonPath.using(JSON_PATH_CONFIG).parse(rawValue.toString()).json();
                    } catch (Exception e) {
                        return Collections.singletonMap("value", rawValue);
                    }
                case "array":
                    if (rawValue instanceof List) {
                        return rawValue;
                    } else if (rawValue instanceof Object[]) {
                        return Arrays.asList((Object[]) rawValue);
                    }
                    // 如果不是数组，包装为单元素数组
                    return Collections.singletonList(rawValue);
                default:
                    log.warn("Unsupported target type: {}", targetType);
                    return rawValue;
            }
        } catch (Exception e) {
            log.error("Error converting value '{}' to type '{}': {}", rawValue, targetType, e.getMessage());
            return rawValue;
        }
    }

    /**
     * 将字符串值转换为目标类型
     */
    private Object convertToTargetType(String value, String targetType) {
        if (!StringUtils.hasText(value) || targetType == null) {
            return value;
        }

        try {
            switch (targetType.toLowerCase()) {
                case "string":
                    return value;
                case "number":
                    try {
                        return new BigDecimal(value);
                    } catch (NumberFormatException e) {
                        try {
                            return Integer.parseInt(value);
                        } catch (NumberFormatException e2) {
                            return Double.parseDouble(value);
                        }
                    }
                case "boolean":
                    String lowerValue = value.toLowerCase();
                    return "true".equals(lowerValue) || "1".equals(lowerValue) || "yes".equals(lowerValue) || "on".equals(lowerValue);
                case "object":
                    try {
                        return JsonPath.using(JSON_PATH_CONFIG).parse(value).json();
                    } catch (Exception e) {
                        return Collections.singletonMap("value", value);
                    }
                case "array":
                    try {
                        Object parsed = JsonPath.using(JSON_PATH_CONFIG).parse(value).json();
                        if (parsed instanceof List) {
                            return parsed;
                        }
                        return Collections.singletonList(parsed);
                    } catch (Exception e) {
                        return Collections.singletonList(value);
                    }
                default:
                    log.warn("Unsupported target type: {}", targetType);
                    return value;
            }
        } catch (Exception e) {
            log.error("Error converting string '{}' to type '{}': {}", value, targetType, e.getMessage());
            return value;
        }
    }

    /**
     * 验证所有解析规则
     */
    public List<String> validateParsingRules(List<WebhookClientCreateRequest.ParsingRule> parsingRules) {
        List<String> errors = new ArrayList<>();
        if (parsingRules == null) {
            return errors;
        }

        for (WebhookClientCreateRequest.ParsingRule rule : parsingRules) {
            if (!StringUtils.hasText(rule.getPath())) {
                errors.add("JSON Path不能为空");
                continue;
            }

            if (!validateJsonPath(rule.getPath())) {
                errors.add("无效的JSON Path表达式: " + rule.getPath());
            }

            if (!StringUtils.hasText(rule.getName())) {
                errors.add("字段名称不能为空");
            }

            if (!StringUtils.hasText(rule.getType())) {
                errors.add("字段类型不能为空");
            } else if (!SUPPORTED_TYPES.contains(rule.getType().toLowerCase())) {
                errors.add("不支持的字段类型: " + rule.getType() + "，支持的类型: " + String.join(", ", SUPPORTED_TYPES));
            }
        }

        // 检查重复的字段名称
        Map<String, Long> nameCounts = parsingRules.stream()
                .map(WebhookClientCreateRequest.ParsingRule::getName)
                .filter(StringUtils::hasText)
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()));

        nameCounts.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .forEach(entry -> errors.add("重复的字段名称: " + entry.getKey()));

        return errors;
    }
}