package com.directive.orchestration;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * 指令实例配置
 * 支持两种格式：
 * 1. 标准格式：{name, nameSpace, payload}
 * 2. 兼容格式：{type, params}
 */
public class DirectiveInstance {

    // 支持 name 和 type 两种字段名（向后兼容）
    @JsonProperty("name")
    @JsonAlias({"type"})
    private String name;

    // 命名空间，用于支持同名指令的隔离
    @JsonProperty("nameSpace")
    @JsonAlias({"namespace"})
    private String nameSpace;

    // 支持 payload 和 params 两种字段名（向后兼容）
    @JsonProperty("payload")
    @JsonAlias({"params"})
    private Map<String, Object> payload;

    // 可选：条件表达式
    private String condition;

    // 可选：输出变量名
    private String output;

    public DirectiveInstance() {
    }

    public DirectiveInstance(String name, Map<String, Object> payload) {
        this.name = name;
        this.payload = payload;
    }

    public DirectiveInstance(String name, String nameSpace, Map<String, Object> payload) {
        this.name = name;
        this.nameSpace = nameSpace;
        this.payload = payload;
    }

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameSpace() {
        return nameSpace;
    }

    public void setNameSpace(String nameSpace) {
        this.nameSpace = nameSpace;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    // 兼容性方法：支持旧的 type 字段名
    @JsonAlias("type")
    public void setType(String type) {
        this.name = type;
    }

    public String getType() {
        return this.name;
    }

    // 兼容性方法：支持旧的 params 字段名
    @JsonAlias("params")
    public void setParams(Map<String, Object> params) {
        this.payload = params;
    }

    public Map<String, Object> getParams() {
        return this.payload;
    }

    /**
     * 获取完整的指令标识（包含命名空间）
     */
    public String getFullName() {
        if (nameSpace != null && !nameSpace.isEmpty()) {
            return nameSpace + ":" + name;
        }
        return name;
    }

    @Override
    public String toString() {
        return "DirectiveInstance{" +
                "name='" + name + '\'' +
                ", nameSpace='" + nameSpace + '\'' +
                ", payload=" + payload +
                ", condition='" + condition + '\'' +
                ", output='" + output + '\'' +
                '}';
    }
}
