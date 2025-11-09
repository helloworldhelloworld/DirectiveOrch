package com.directive.core;

import java.util.*;

/**
 * 指令 Schema 定义
 * 定义参数结构、类型、验证规则
 */
public class DirectiveSchema {

    private final Map<String, ParameterDefinition> parameters;

    public DirectiveSchema(Map<String, ParameterDefinition> parameters) {
        this.parameters = parameters != null ? parameters : new HashMap<>();
    }

    public Map<String, ParameterDefinition> getParameters() {
        return Collections.unmodifiableMap(parameters);
    }

    /**
     * 验证参数
     */
    public void validate(Map<String, Object> params) throws DirectiveValidationException {
        if (params == null) {
            params = new HashMap<>();
        }

        // 检查必需参数
        for (Map.Entry<String, ParameterDefinition> entry : parameters.entrySet()) {
            String paramName = entry.getKey();
            ParameterDefinition def = entry.getValue();

            if (def.isRequired() && !params.containsKey(paramName)) {
                throw new DirectiveValidationException(
                        "Missing required parameter: " + paramName);
            }
        }

        // 验证参数类型
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String paramName = entry.getKey();
            Object value = entry.getValue();

            ParameterDefinition def = parameters.get(paramName);
            if (def == null) {
                // 未知参数，可以选择忽略或抛出异常
                continue;
            }

            def.validateValue(value, paramName);
        }
    }

    /**
     * 应用默认值
     */
    public Map<String, Object> applyDefaults(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>(params != null ? params : new HashMap<>());

        for (Map.Entry<String, ParameterDefinition> entry : parameters.entrySet()) {
            String paramName = entry.getKey();
            ParameterDefinition def = entry.getValue();

            if (!result.containsKey(paramName) && def.getDefaultValue() != null) {
                result.put(paramName, def.getDefaultValue());
            }
        }

        return result;
    }

    /**
     * Builder 模式创建 Schema
     */
    public static class Builder {
        private final Map<String, ParameterDefinition> parameters = new LinkedHashMap<>();

        public Builder parameter(String name, ParameterDefinition definition) {
            parameters.put(name, definition);
            return this;
        }

        public Builder requiredString(String name, String description) {
            return parameter(name, ParameterDefinition.builder()
                    .type(ParameterType.STRING)
                    .description(description)
                    .required(true)
                    .build());
        }

        public Builder optionalString(String name, String description, String defaultValue) {
            return parameter(name, ParameterDefinition.builder()
                    .type(ParameterType.STRING)
                    .description(description)
                    .required(false)
                    .defaultValue(defaultValue)
                    .build());
        }

        public Builder requiredNumber(String name, String description) {
            return parameter(name, ParameterDefinition.builder()
                    .type(ParameterType.NUMBER)
                    .description(description)
                    .required(true)
                    .build());
        }

        public Builder requiredObject(String name, String description) {
            return parameter(name, ParameterDefinition.builder()
                    .type(ParameterType.OBJECT)
                    .description(description)
                    .required(true)
                    .build());
        }

        public DirectiveSchema build() {
            return new DirectiveSchema(parameters);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
