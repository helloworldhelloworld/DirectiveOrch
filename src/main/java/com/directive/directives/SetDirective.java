package com.directive.directives;

import com.directive.core.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Set 指令 - 设置变量
 */
public class SetDirective extends AbstractDirective {

    public SetDirective() {
        super("set", "设置上下文变量", DirectiveSchema.builder()
                .requiredString("name", "变量名")
                .parameter("value", ParameterDefinition.builder()
                        .type(ParameterType.ANY)
                        .description("变量值")
                        .required(true)
                        .build())
                .build());
    }

    @Override
    protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
        String name = (String) params.get("name");
        Object value = params.get("value");

        context.setVariable(name, value);

        Map<String, Object> result = new HashMap<>();
        result.put("name", name);
        result.put("value", value);

        return result;
    }
}
