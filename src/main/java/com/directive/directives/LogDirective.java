package com.directive.directives;

import com.directive.core.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Log 指令 - 打印日志
 */
public class LogDirective extends AbstractDirective {

    public LogDirective() {
        super("log", "打印日志信息", DirectiveSchema.builder()
                .requiredString("message", "要打印的消息")
                .parameter("level", ParameterDefinition.builder()
                        .type(ParameterType.STRING)
                        .description("日志级别")
                        .enumValues("info", "warn", "error", "debug")
                        .defaultValue("info")
                        .build())
                .build());
    }

    @Override
    protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
        String message = (String) params.get("message");
        String level = (String) params.get("level");

        String prefix = "[" + level.toUpperCase() + "]";
        System.out.println(prefix + " " + message);

        Map<String, Object> result = new HashMap<>();
        result.put("logged", true);
        result.put("message", message);
        result.put("level", level);

        return result;
    }
}
