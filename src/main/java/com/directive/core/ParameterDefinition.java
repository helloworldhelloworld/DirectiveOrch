package com.directive.core;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 参数定义
 */
public class ParameterDefinition {

    private final ParameterType type;
    private final String description;
    private final boolean required;
    private final Object defaultValue;
    private final List<Object> enumValues;

    private ParameterDefinition(Builder builder) {
        this.type = builder.type;
        this.description = builder.description;
        this.required = builder.required;
        this.defaultValue = builder.defaultValue;
        this.enumValues = builder.enumValues;
    }

    public ParameterType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public boolean isRequired() {
        return required;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public List<Object> getEnumValues() {
        return enumValues;
    }

    /**
     * 验证值是否符合定义
     */
    public void validateValue(Object value, String paramName) throws DirectiveValidationException {
        if (value == null) {
            if (required) {
                throw new DirectiveValidationException("Parameter '" + paramName + "' is required");
            }
            return;
        }

        // 跳过模板变量的验证
        if (value instanceof String) {
            String strValue = (String) value;
            if (strValue.contains("{{") || strValue.startsWith("${{")) {
                return;
            }
        }

        // 类型验证
        if (!type.isValidValue(value)) {
            throw new DirectiveValidationException(
                    "Parameter '" + paramName + "' expects type " + type +
                            ", but got " + value.getClass().getSimpleName());
        }

        // 枚举值验证
        if (enumValues != null && !enumValues.isEmpty() && !enumValues.contains(value)) {
            throw new DirectiveValidationException(
                    "Parameter '" + paramName + "' must be one of " + enumValues +
                            ", but got " + value);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ParameterType type = ParameterType.STRING;
        private String description = "";
        private boolean required = false;
        private Object defaultValue;
        private List<Object> enumValues;

        public Builder type(ParameterType type) {
            this.type = type;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder required(boolean required) {
            this.required = required;
            return this;
        }

        public Builder defaultValue(Object defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder enumValues(Object... values) {
            this.enumValues = Arrays.asList(values);
            return this;
        }

        public ParameterDefinition build() {
            return new ParameterDefinition(this);
        }
    }
}
