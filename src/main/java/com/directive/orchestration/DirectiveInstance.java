package com.directive.orchestration;

import java.util.Map;

/**
 * 指令实例配置
 */
public class DirectiveInstance {

    private String type;
    private Map<String, Object> params;
    private String condition;
    private String output;

    public DirectiveInstance() {
    }

    public DirectiveInstance(String type, Map<String, Object> params) {
        this.type = type;
        this.params = params;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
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

    @Override
    public String toString() {
        return "DirectiveInstance{" +
                "type='" + type + '\'' +
                ", params=" + params +
                ", condition='" + condition + '\'' +
                ", output='" + output + '\'' +
                '}';
    }
}
