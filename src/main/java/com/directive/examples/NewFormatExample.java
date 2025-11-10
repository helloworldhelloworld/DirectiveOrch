package com.directive.examples;

import com.directive.DirectiveOrchestrator;
import com.directive.orchestration.*;

import java.util.*;

/**
 * 新格式验证示例
 * 验证 {name, nameSpace, payload} 格式是否可用
 */
public class NewFormatExample {

    public static void main(String[] args) {
        System.out.println("=== 验证新格式：{name, nameSpace, payload} ===\n");

        // 1. 创建编排器
        DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();

        // 2. 构建编排配置 - 使用新格式
        OrchestrationConfig config = new OrchestrationConfig();
        config.setName("new-format-test");
        config.setDescription("验证新的指令格式");

        List<DirectiveInstance> directives = new ArrayList<>();

        // 测试 1：使用新格式（name + payload）
        System.out.println("测试 1: 使用新格式 {name, payload}");
        DirectiveInstance directive1 = new DirectiveInstance();
        directive1.setName("log");  // 使用 name 而不是 type
        directive1.setPayload(createMap(  // 使用 payload 而不是 params
                "message", "使用新格式：name + payload",
                "level", "info"
        ));
        directives.add(directive1);

        // 测试 2：使用新格式（name + nameSpace + payload）
        System.out.println("测试 2: 使用新格式 {name, nameSpace, payload}");
        DirectiveInstance directive2 = new DirectiveInstance();
        directive2.setName("set");
        directive2.setNameSpace("custom");  // 添加命名空间
        directive2.setPayload(createMap(
                "name", "username",
                "value", "Alice"
        ));
        directives.add(directive2);

        // 测试 3：验证命名空间隔离
        System.out.println("测试 3: 验证命名空间隔离");

        // 全局 set 指令
        DirectiveInstance directive3 = new DirectiveInstance();
        directive3.setName("set");
        directive3.setPayload(createMap(
                "name", "age",
                "value", 25
        ));
        directive3.setOutput("globalSetResult");
        directives.add(directive3);

        // 测试 4：使用模板变量
        System.out.println("测试 4: 使用模板变量");
        DirectiveInstance directive4 = new DirectiveInstance();
        directive4.setName("log");
        directive4.setPayload(createMap(
                "message", "User: {{username}}, Age: {{age}}",
                "level", "info"
        ));
        directives.add(directive4);

        // 测试 5：数学运算
        System.out.println("测试 5: 数学运算");
        DirectiveInstance directive5 = new DirectiveInstance();
        directive5.setName("math");
        directive5.setPayload(createMap(
                "operation", "add",
                "operands", Arrays.asList(10, 20, 30)
        ));
        directive5.setOutput("mathResult");
        directives.add(directive5);

        // 测试 6：条件执行
        System.out.println("测试 6: 条件执行");
        DirectiveInstance directive6 = new DirectiveInstance();
        directive6.setName("log");
        directive6.setPayload(createMap(
                "message", "Age is greater than 18: {{age}}",
                "level", "info"
        ));
        directive6.setCondition("age > 18");  // 条件表达式
        directives.add(directive6);

        // 测试 7：使用表达式访问输出
        System.out.println("测试 7: 访问输出结果");
        DirectiveInstance directive7 = new DirectiveInstance();
        directive7.setName("log");
        directive7.setPayload(createMap(
                "message", "Math result: {{outputs.mathResult.result}}",
                "level", "info"
        ));
        directives.add(directive7);

        config.setDirectives(directives);

        // 3. 执行编排
        System.out.println("\n=== 开始执行 ===\n");

        Map<String, Object> initialVars = new HashMap<>();
        initialVars.put("environment", "test");

        OrchestrationResult result = orchestrator.getOrchestrator().execute(config, initialVars);

        // 4. 输出结果
        System.out.println("\n=== 执行结果 ===");
        System.out.println("Success: " + result.isSuccess());
        System.out.println("Duration: " + result.getDurationMs() + "ms");

        if (result.isSuccess()) {
            System.out.println("\n变量:");
            result.getVariables().forEach((key, value) ->
                    System.out.println("  " + key + " = " + value));

            System.out.println("\n输出:");
            result.getOutputs().forEach((key, value) ->
                    System.out.println("  " + key + " = " + value));
        } else {
            System.out.println("Error: " + result.getError().getMessage());
            result.getError().printStackTrace();
        }

        // 5. 测试 JSON 格式兼容性
        System.out.println("\n\n=== JSON 格式验证 ===");
        testJsonFormat();
    }

    /**
     * 测试 JSON 格式解析
     */
    private static void testJsonFormat() {
        String jsonConfig = "{\n" +
                "  \"name\": \"json-format-test\",\n" +
                "  \"description\": \"测试 JSON 格式解析\",\n" +
                "  \"directives\": [\n" +
                "    {\n" +
                "      \"name\": \"log\",\n" +
                "      \"nameSpace\": \"test\",\n" +
                "      \"payload\": {\n" +
                "        \"message\": \"JSON 格式测试\",\n" +
                "        \"level\": \"info\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"set\",\n" +
                "      \"payload\": {\n" +
                "        \"name\": \"testVar\",\n" +
                "        \"value\": \"testValue\"\n" +
                "      },\n" +
                "      \"output\": \"setResult\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"log\",\n" +
                "      \"payload\": {\n" +
                "        \"message\": \"Variable value: {{testVar}}\"\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        System.out.println("JSON 配置:\n" + jsonConfig);

        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper =
                new com.fasterxml.jackson.databind.ObjectMapper();
            OrchestrationConfig config = mapper.readValue(jsonConfig, OrchestrationConfig.class);

            DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();
            OrchestrationResult result = orchestrator.getOrchestrator().execute(config);

            System.out.println("\nJSON 解析成功!");
            System.out.println("执行结果: " + (result.isSuccess() ? "成功" : "失败"));

            if (result.isSuccess()) {
                System.out.println("输出: " + result.getOutputs());
            }

        } catch (Exception e) {
            System.out.println("JSON 解析失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Map<String, Object> createMap(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }
}
