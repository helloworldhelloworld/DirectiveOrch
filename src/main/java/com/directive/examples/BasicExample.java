package com.directive.examples;

import com.directive.DirectiveOrchestrator;
import com.directive.orchestration.*;

import java.util.*;

/**
 * 基础示例 - 演示基本用法
 */
public class BasicExample {

    public static void main(String[] args) {
        // 1. 创建 DirectiveOrchestrator
        DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();

        // 2. 构建编排配置
        OrchestrationConfig config = new OrchestrationConfig();
        config.setName("basic-example");
        config.setDescription("基础示例：演示变量、条件和数学运算");

        List<DirectiveInstance> directives = new ArrayList<>();

        // 设置变量
        DirectiveInstance set1 = new DirectiveInstance();
        set1.setType("set");
        set1.setParams(createParams("name", "userName", "value", "Alice"));
        set1.setOutput("setResult");
        directives.add(set1);

        // 打印欢迎消息（使用模板变量）
        DirectiveInstance log1 = new DirectiveInstance();
        log1.setType("log");
        log1.setParams(createParams("message", "Hello, {{userName}}!", "level", "info"));
        directives.add(log1);

        // 数学运算
        DirectiveInstance math1 = new DirectiveInstance();
        math1.setType("math");
        math1.setParams(createParams("operation", "add", "operands", Arrays.asList(10, 20, 30)));
        math1.setOutput("mathResult");
        directives.add(math1);

        // 打印计算结果
        DirectiveInstance log2 = new DirectiveInstance();
        log2.setType("log");
        log2.setParams(createParams("message", "Math result: {{outputs.mathResult.result}}", "level", "info"));
        directives.add(log2);

        // 条件执行示例
        DirectiveInstance set2 = new DirectiveInstance();
        set2.setType("set");
        set2.setParams(createParams("name", "age", "value", 25));
        directives.add(set2);

        // 只在 age > 18 时执行
        DirectiveInstance log3 = new DirectiveInstance();
        log3.setType("log");
        log3.setParams(createParams("message", "{{userName}} is an adult", "level", "info"));
        log3.setCondition("age > 18");
        directives.add(log3);

        config.setDirectives(directives);

        // 3. 执行编排
        System.out.println("=== 开始执行编排 ===\n");

        Map<String, Object> initialVars = new HashMap<>();
        initialVars.put("environment", "development");

        OrchestrationResult result = orchestrator.getOrchestrator().execute(config, initialVars);

        // 4. 输出结果
        System.out.println("\n=== 执行结果 ===");
        System.out.println("Success: " + result.isSuccess());
        System.out.println("Duration: " + result.getDurationMs() + "ms");

        if (result.isSuccess()) {
            System.out.println("\nOutputs:");
            result.getOutputs().forEach((key, value) ->
                    System.out.println("  " + key + ": " + value));
        } else {
            System.out.println("Error: " + result.getError().getMessage());
        }
    }

    private static Map<String, Object> createParams(Object... keyValues) {
        Map<String, Object> params = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            params.put((String) keyValues[i], keyValues[i + 1]);
        }
        return params;
    }
}
