package com.directive.examples;

import com.directive.DirectiveOrchestrator;
import com.directive.core.*;
import com.directive.orchestration.*;

import java.util.*;

/**
 * 自定义指令示例
 */
public class CustomDirectiveExample {

    /**
     * 自定义指令：字符串转大写
     */
    static class UpperCaseDirective extends AbstractDirective {
        public UpperCaseDirective() {
            super("uppercase", "将字符串转换为大写", DirectiveSchema.builder()
                    .requiredString("input", "输入字符串")
                    .build());
        }

        @Override
        protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
            String input = (String) params.get("input");
            String output = input.toUpperCase();

            Map<String, Object> result = new HashMap<>();
            result.put("input", input);
            result.put("output", output);
            return result;
        }
    }

    /**
     * 自定义指令：字符串拼接
     */
    static class ConcatDirective extends AbstractDirective {
        public ConcatDirective() {
            super("concat", "拼接字符串", DirectiveSchema.builder()
                    .parameter("strings", ParameterDefinition.builder()
                            .type(ParameterType.ARRAY)
                            .description("要拼接的字符串列表")
                            .required(true)
                            .build())
                    .optionalString("separator", "分隔符", "")
                    .build());
        }

        @Override
        protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
            List<?> strings = (List<?>) params.get("strings");
            String separator = (String) params.get("separator");

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < strings.size(); i++) {
                sb.append(strings.get(i));
                if (i < strings.size() - 1) {
                    sb.append(separator);
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("result", sb.toString());
            return result;
        }
    }

    public static void main(String[] args) {
        // 1. 创建编排器
        DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();

        // 2. 注册自定义指令
        orchestrator.getRegistry().register(new UpperCaseDirective());
        orchestrator.getRegistry().register(new ConcatDirective());

        System.out.println("已注册指令: " + orchestrator.getRegistry().getAllNames());
        System.out.println();

        // 3. 构建工作流
        OrchestrationConfig config = new OrchestrationConfig();
        config.setName("custom-directive-example");

        List<DirectiveInstance> directives = new ArrayList<>();

        // 设置变量
        DirectiveInstance set1 = new DirectiveInstance();
        set1.setType("set");
        set1.setParams(createParams("name", "text", "value", "hello world"));
        directives.add(set1);

        // 转大写
        DirectiveInstance upper = new DirectiveInstance();
        upper.setType("uppercase");
        upper.setParams(createParams("input", "{{text}}"));
        upper.setOutput("upperResult");
        directives.add(upper);

        // 打印结果
        DirectiveInstance log1 = new DirectiveInstance();
        log1.setType("log");
        log1.setParams(createParams("message", "Uppercase: {{outputs.upperResult.output}}"));
        directives.add(log1);

        // 字符串拼接
        DirectiveInstance concat = new DirectiveInstance();
        concat.setType("concat");
        concat.setParams(createParams(
                "strings", Arrays.asList("Java", "Directive", "Orchestrator"),
                "separator", "-"
        ));
        concat.setOutput("concatResult");
        directives.add(concat);

        // 打印拼接结果
        DirectiveInstance log2 = new DirectiveInstance();
        log2.setType("log");
        log2.setParams(createParams("message", "Concat: {{outputs.concatResult.result}}"));
        directives.add(log2);

        config.setDirectives(directives);

        // 4. 执行
        System.out.println("=== 执行自定义指令工作流 ===\n");
        OrchestrationResult result = orchestrator.getOrchestrator().execute(config);

        System.out.println("\n=== 结果 ===");
        System.out.println("Success: " + result.isSuccess());
        System.out.println("Duration: " + result.getDurationMs() + "ms");

        if (result.isSuccess()) {
            System.out.println("\nOutputs:");
            result.getOutputs().forEach((key, value) ->
                    System.out.println("  " + key + ": " + value));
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
