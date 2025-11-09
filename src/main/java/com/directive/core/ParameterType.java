package com.directive.core;

import java.util.List;
import java.util.Map;

/**
 * 参数类型枚举
 */
public enum ParameterType {
    STRING {
        @Override
        public boolean isValidValue(Object value) {
            return value instanceof String;
        }
    },
    NUMBER {
        @Override
        public boolean isValidValue(Object value) {
            return value instanceof Number;
        }
    },
    BOOLEAN {
        @Override
        public boolean isValidValue(Object value) {
            return value instanceof Boolean;
        }
    },
    ARRAY {
        @Override
        public boolean isValidValue(Object value) {
            return value instanceof List;
        }
    },
    OBJECT {
        @Override
        public boolean isValidValue(Object value) {
            return value instanceof Map;
        }
    },
    ANY {
        @Override
        public boolean isValidValue(Object value) {
            return true;
        }
    };

    public abstract boolean isValidValue(Object value);
}
