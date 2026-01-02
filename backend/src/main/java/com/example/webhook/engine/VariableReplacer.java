package com.example.webhook.engine;

import java.util.Map;

/**
 * 变量替换引擎接口
 * 支持在字符串中使用${varName}格式引用上下文变量
 */
public interface VariableReplacer {

    /**
     * 替换字符串中的变量占位符
     *
     * @param input    输入字符串，可能包含${varName}格式的变量占位符
     * @param context  上下文变量Map
     * @return 替换后的字符串
     */
    String replaceVariables(String input, Map<String, Object> context);

    /**
     * 批量替换Map中的变量占位符
     *
     * @param inputMap 输入Map，key和value都可能包含变量占位符
     * @param context  上下文变量Map
     * @return 替换后的Map
     */
    Map<String, String> replaceVariablesInMap(Map<String, String> inputMap, Map<String, Object> context);

    /**
     * 替换URL中的变量占位符
     * 特殊处理：URL中的路径参数和查询参数
     *
     * @param url      输入URL，可能包含${varName}格式的变量占位符
     * @param context  上下文变量Map
     * @return 替换后的URL
     */
    String replaceVariablesInUrl(String url, Map<String, Object> context);

    /**
     * 检查字符串是否包含变量占位符
     *
     * @param input 输入字符串
     * @return 如果包含${varName}格式的占位符则返回true
     */
    boolean containsVariables(String input);
}