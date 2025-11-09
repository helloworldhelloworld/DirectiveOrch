package com.directive.renderer;

import com.directive.core.ExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 默认值渲染器实现
 * 使用 Spring Expression Language (SpEL) 进行表达式计算
 */
public class DefaultValueRenderer implements ValueRenderer {

    private static final Logger logger = LoggerFactory.getLogger(DefaultValueRenderer.class);

    // 模板变量模式: {{variable}}
    private static final Pattern TEMPLATE_PATTERN = Pattern.compile("\\{\\{([^}]+)}}");

    // 表达式模式: ${{expression}}
    private static final Pattern EXPRESSION_PATTERN = Pattern.compile("^\\$\\{\\{(.+)}}$");

    private final ExpressionParser parser = new SpelExpressionParser();

    @Override
    public Object render(Object value, ExecutionContext context) {
        if (value == null) {
            return null;
        }

        if (value instanceof String) {
            return renderString((String) value, context);
        } else if (value instanceof List) {
            return renderList((List<?>) value, context);
        } else if (value instanceof Map) {
            return renderMap((Map<?, ?>) value, context);
        }

        return value;
    }

    @Override
    public String renderString(String template, ExecutionContext context) {
        if (template == null || template.isEmpty()) {
            return template;
        }

        // 检查是否是表达式 ${{expression}}
        Matcher expressionMatcher = EXPRESSION_PATTERN.matcher(template);
        if (expressionMatcher.matches()) {
            String expression = expressionMatcher.group(1);
            Object result = evaluateExpression(expression, context);
            return result != null ? result.toString() : null;
        }

        // 处理模板变量 {{variable}}
        Matcher matcher = TEMPLATE_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();
        boolean hasTemplate = false;

        while (matcher.find()) {
            hasTemplate = true;
            String path = matcher.group(1).trim();
            Object value = resolveValue(path, context);
            String replacement = value != null ? value.toString() : matcher.group(0);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        // 如果整个字符串是一个模板变量，返回原始类型
        if (template.matches("^\\{\\{[^}]+}}$") && hasTemplate) {
            String path = template.substring(2, template.length() - 2).trim();
            return String.valueOf(resolveValue(path, context));
        }

        return result.toString();
    }

    @Override
    public boolean evaluateCondition(String condition, ExecutionContext context) {
        if (condition == null || condition.trim().isEmpty()) {
            return true;
        }

        try {
            Object result = evaluateExpression(condition, context);
            return result != null && (Boolean) result;
        } catch (Exception e) {
            logger.error("Failed to evaluate condition: {}", condition, e);
            return false;
        }
    }

    /**
     * 渲染 List
     */
    private List<Object> renderList(List<?> list, ExecutionContext context) {
        List<Object> result = new ArrayList<>();
        for (Object item : list) {
            result.add(render(item, context));
        }
        return result;
    }

    /**
     * 渲染 Map
     */
    private Map<String, Object> renderMap(Map<?, ?> map, ExecutionContext context) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = entry.getKey().toString();
            Object value = render(entry.getValue(), context);
            result.put(key, value);
        }
        return result;
    }

    /**
     * 解析值路径
     * 支持: variable, context.variable, output.variable, nested.path
     */
    private Object resolveValue(String path, ExecutionContext context) {
        String[] parts = path.split("\\.");

        // 处理 context.xxx, variables.xxx
        if (parts.length > 1 && ("context".equals(parts[0]) || "variables".equals(parts[0]))) {
            return getNestedValue(context.getVariables(), Arrays.copyOfRange(parts, 1, parts.length));
        }

        // 处理 output.xxx, outputs.xxx
        if (parts.length > 1 && ("output".equals(parts[0]) || "outputs".equals(parts[0]))) {
            return getNestedValue(context.getOutputs(), Arrays.copyOfRange(parts, 1, parts.length));
        }

        // 默认从 variables 查找
        Object value = getNestedValue(context.getVariables(), parts);
        if (value != null) {
            return value;
        }

        // 从 outputs 查找
        return getNestedValue(context.getOutputs(), parts);
    }

    /**
     * 获取嵌套值
     */
    private Object getNestedValue(Map<String, Object> map, String[] path) {
        Object current = map;

        for (String key : path) {
            if (current == null) {
                return null;
            }

            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(key);
            } else {
                return null;
            }
        }

        return current;
    }

    /**
     * 使用 SpEL 计算表达式
     */
    private Object evaluateExpression(String expression, ExecutionContext context) {
        try {
            StandardEvaluationContext evalContext = new StandardEvaluationContext();

            // 注入上下文变量
            evalContext.setVariable("context", context);
            evalContext.setVariable("variables", context.getVariables());
            evalContext.setVariable("outputs", context.getOutputs());

            // 将所有变量添加到根对象
            evalContext.setRootObject(context.getVariables());

            Expression exp = parser.parseExpression(expression);
            return exp.getValue(evalContext);

        } catch (Exception e) {
            logger.error("Failed to evaluate expression: {}", expression, e);
            throw new RuntimeException("Expression evaluation failed: " + expression, e);
        }
    }
}
