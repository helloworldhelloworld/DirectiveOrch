package com.directive.core;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 执行上下文
 * 线程安全的上下文管理
 */
public class ExecutionContext {

    private final Map<String, Object> variables;
    private final Map<String, Object> outputs;
    private final Map<String, Object> metadata;

    public ExecutionContext() {
        this.variables = new ConcurrentHashMap<>();
        this.outputs = new ConcurrentHashMap<>();
        this.metadata = new ConcurrentHashMap<>();
    }

    public ExecutionContext(Map<String, Object> initialVariables) {
        this();
        if (initialVariables != null) {
            this.variables.putAll(initialVariables);
        }
    }

    // === Variables ===

    public void setVariable(String name, Object value) {
        variables.put(name, value);
    }

    public Object getVariable(String name) {
        return variables.get(name);
    }

    public Map<String, Object> getVariables() {
        return new HashMap<>(variables);
    }

    public void setVariables(Map<String, Object> vars) {
        if (vars != null) {
            variables.putAll(vars);
        }
    }

    // === Outputs ===

    public void setOutput(String name, Object value) {
        outputs.put(name, value);
    }

    public Object getOutput(String name) {
        return outputs.get(name);
    }

    public Map<String, Object> getOutputs() {
        return new HashMap<>(outputs);
    }

    // === Metadata ===

    public void setMetadata(String key, Object value) {
        metadata.put(key, value);
    }

    public Object getMetadata(String key) {
        return metadata.get(key);
    }

    public Map<String, Object> getAllMetadata() {
        return new HashMap<>(metadata);
    }

    // === Utility ===

    /**
     * 创建子上下文（用于嵌套执行）
     */
    public ExecutionContext createChildContext() {
        ExecutionContext child = new ExecutionContext();
        child.variables.putAll(this.variables);
        child.outputs.putAll(this.outputs);
        child.metadata.putAll(this.metadata);
        return child;
    }

    /**
     * 合并子上下文的输出
     */
    public void mergeChildOutputs(ExecutionContext child) {
        this.outputs.putAll(child.outputs);
    }

    /**
     * 清空上下文
     */
    public void clear() {
        variables.clear();
        outputs.clear();
        metadata.clear();
    }

    @Override
    public String toString() {
        return "ExecutionContext{" +
                "variables=" + variables +
                ", outputs=" + outputs +
                ", metadata=" + metadata +
                '}';
    }
}
