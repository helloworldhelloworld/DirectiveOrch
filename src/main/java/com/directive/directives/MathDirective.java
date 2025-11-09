package com.directive.directives;

import com.directive.core.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Math 指令 - 数学运算
 */
public class MathDirective extends AbstractDirective {

    public MathDirective() {
        super("math", "执行数学运算", DirectiveSchema.builder()
                .parameter("operation", ParameterDefinition.builder()
                        .type(ParameterType.STRING)
                        .description("运算类型")
                        .enumValues("add", "subtract", "multiply", "divide", "power", "sqrt")
                        .required(true)
                        .build())
                .parameter("operands", ParameterDefinition.builder()
                        .type(ParameterType.ARRAY)
                        .description("操作数")
                        .required(true)
                        .build())
                .build());
    }

    @Override
    protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
        String operation = (String) params.get("operation");
        List<?> operands = (List<?>) params.get("operands");

        double result;
        switch (operation) {
            case "add":
                result = operands.stream()
                        .mapToDouble(this::toDouble)
                        .sum();
                break;
            case "subtract":
                result = operands.stream()
                        .mapToDouble(this::toDouble)
                        .reduce((a, b) -> a - b)
                        .orElse(0);
                break;
            case "multiply":
                result = operands.stream()
                        .mapToDouble(this::toDouble)
                        .reduce(1, (a, b) -> a * b);
                break;
            case "divide":
                result = operands.stream()
                        .mapToDouble(this::toDouble)
                        .reduce((a, b) -> a / b)
                        .orElse(0);
                break;
            case "power":
                result = Math.pow(toDouble(operands.get(0)), toDouble(operands.get(1)));
                break;
            case "sqrt":
                result = Math.sqrt(toDouble(operands.get(0)));
                break;
            default:
                throw new IllegalArgumentException("Unknown operation: " + operation);
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("result", result);
        resultMap.put("operation", operation);
        resultMap.put("operands", operands);

        return resultMap;
    }

    private double toDouble(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return Double.parseDouble(obj.toString());
    }
}
