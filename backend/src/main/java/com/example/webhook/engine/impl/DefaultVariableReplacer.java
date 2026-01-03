package com.example.webhook.engine.impl;

import com.example.webhook.engine.VariableReplacer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 默认变量替换引擎实现
 */
@Slf4j
@Component
public class DefaultVariableReplacer implements VariableReplacer {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\$\\{([^}]+)\\}");
    private static final Pattern URL_PATH_PATTERN = Pattern.compile("\\$\\{([^}]+)\\}(?![^?&]*=)");
    private static final Pattern URL_QUERY_PATTERN = Pattern.compile("([?&][^=]*)=\\$\\{([^}]+)\\}");

    @Override
    public String replaceVariables(String input, Map<String, Object> context) {
        if (!StringUtils.hasText(input) || context == null || context.isEmpty()) {
            return input;
        }

        if (!containsVariables(input)) {
            return input;
        }

        try {
            StringBuffer result = new StringBuffer();
            Matcher matcher = VARIABLE_PATTERN.matcher(input);

            while (matcher.find()) {
                String variableName = matcher.group(1);
                Object value = getNestedValue(context, variableName);

                if (value == null) {
                    log.warn("Variable '{}' not found in context, keeping placeholder", variableName);
                    matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                } else {
                    matcher.appendReplacement(result, Matcher.quoteReplacement(value.toString()));
                }
            }

            matcher.appendTail(result);
            return result.toString();
        } catch (Exception e) {
            log.error("Error replacing variables in string: {}", input, e);
            return input;
        }
    }

    @Override
    public Map<String, String> replaceVariablesInMap(Map<String, String> inputMap, Map<String, Object> context) {
        if (inputMap == null || inputMap.isEmpty() || context == null || context.isEmpty()) {
            return inputMap;
        }

        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : inputMap.entrySet()) {
            String key = replaceVariables(entry.getKey(), context);
            String value = replaceVariables(entry.getValue(), context);
            result.put(key, value);
        }

        return result;
    }

    @Override
    public String replaceVariablesInUrl(String url, Map<String, Object> context) {
        if (!StringUtils.hasText(url) || context == null || context.isEmpty()) {
            return url;
        }

        if (!containsVariables(url)) {
            return url;
        }

        try {
            // 先替换路径部分
            String result = url;

            // 替换路径中的变量（不在查询参数中的变量）
            Matcher pathMatcher = URL_PATH_PATTERN.matcher(result);
            StringBuffer pathBuffer = new StringBuffer();
            while (pathMatcher.find()) {
                String variableName = pathMatcher.group(1);
                Object value = context.get(variableName);

                if (value == null) {
                    log.warn("Variable '{}' not found in context for URL path, keeping placeholder", variableName);
                    pathMatcher.appendReplacement(pathBuffer, Matcher.quoteReplacement(pathMatcher.group(0)));
                } else {
                    String encodedValue = URLEncoder.encode(value.toString(), StandardCharsets.UTF_8.toString());
                    pathMatcher.appendReplacement(pathBuffer, Matcher.quoteReplacement(encodedValue));
                }
            }
            pathMatcher.appendTail(pathBuffer);
            result = pathBuffer.toString();

            // 替换查询参数中的变量
            Matcher queryMatcher = URL_QUERY_PATTERN.matcher(result);
            StringBuffer queryBuffer = new StringBuffer();
            while (queryMatcher.find()) {
                String prefix = queryMatcher.group(1); // [?&]部分
                String variableName = queryMatcher.group(2);
                Object value = context.get(variableName);

                if (value == null) {
                    log.warn("Variable '{}' not found in context for URL query, keeping placeholder", variableName);
                    queryMatcher.appendReplacement(queryBuffer, Matcher.quoteReplacement(queryMatcher.group(0)));
                } else {
                    String encodedValue = URLEncoder.encode(value.toString(), StandardCharsets.UTF_8.toString());
                    queryMatcher.appendReplacement(queryBuffer, Matcher.quoteReplacement(prefix + "=" + encodedValue));
                }
            }
            queryMatcher.appendTail(queryBuffer);
            result = queryBuffer.toString();

            return result;
        } catch (Exception e) {
            log.error("Error replacing variables in URL: {}", url, e);
            return url;
        }
    }

    @Override
    public boolean containsVariables(String input) {
        if (!StringUtils.hasText(input)) {
            return false;
        }
        return VARIABLE_PATTERN.matcher(input).find();
    }

    /**
     * 提取字符串中所有的变量名
     */
    public Map<String, Boolean> extractVariables(String input, Map<String, Object> context) {
        Map<String, Boolean> result = new HashMap<>();
        if (!StringUtils.hasText(input)) {
            return result;
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(input);
        while (matcher.find()) {
            String variableName = matcher.group(1);
            boolean exists = context != null && getNestedValue(context, variableName) != null;
            result.put(variableName, exists);
        }

        return result;
    }

    /**
     * 验证所有变量是否都存在
     */
    public boolean validateVariables(String input, Map<String, Object> context) {
        if (!containsVariables(input)) {
            return true;
        }

        Map<String, Boolean> variables = extractVariables(input, context);
        return variables.values().stream().allMatch(Boolean::booleanValue);
    }

    /**
     * 从嵌套Map中获取值
     * 支持点号分隔的路径，如：variables.userId
     */
    private Object getNestedValue(Map<String, Object> context, String variableName) {
        if (context == null || variableName == null) {
            return null;
        }

        // 如果变量名包含点号，尝试点号分隔的路径查找
        if (variableName.contains(".")) {
            String[] parts = variableName.split("\\.");
            Map<String, Object> current = context;

            for (int i = 0; i < parts.length - 1; i++) {
                Object next = current.get(parts[i]);
                if (next instanceof Map) {
                    current = (Map<String, Object>) next;
                } else {
                    return null; // 路径不完整
                }
            }
            return current.get(parts[parts.length - 1]);
        }

        // 简单查找：先在顶层查找
        Object value = context.get(variableName);
        if (value != null) {
            return value;
        }

        // 如果顶层找不到，尝试在嵌套的Map中查找（递归查找）
        // 这支持 ${timestamp} 在 {"context": {"timestamp": 123}} 这样的结构中
        return findValueRecursively(context, variableName);
    }

    /**
     * 递归在嵌套Map中查找值
     */
    private Object findValueRecursively(Map<String, Object> map, String key) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getKey().equals(key)) {
                return entry.getValue();
            }
            if (entry.getValue() instanceof Map) {
                Object result = findValueRecursively((Map<String, Object>) entry.getValue(), key);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
