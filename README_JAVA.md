# DirectiveOrch - Java 实现

基于 Schema 的高扩展性指令编排系统 - Java 实现版本

## 核心特性

### 🏗️ 高扩展性架构设计

- **策略模式** - `Directive` 接口，每个指令都是独立的策略
- **工厂模式** - `DirectiveFactory` 支持动态创建指令实例
- **SPI 机制** - `DirectiveProvider` 接口支持插件化扩展
- **Builder 模式** - 流畅的 API 构建复杂对象
- **模板方法模式** - `AbstractDirective` 提供通用流程，子类专注业务逻辑

### 🎯 核心功能

- **Schema 驱动** - 使用 `DirectiveSchema` 定义参数结构和验证规则
- **动态值渲染** - 支持模板变量 `{{variable}}` 和 SpEL 表达式
- **多种执行模式** - 顺序执行、并行执行、条件执行
- **类型安全** - 强类型参数定义和验证
- **线程安全** - 使用 `ConcurrentHashMap` 保证并发安全
- **扩展性强** - 轻松实现自定义指令和插件

## 项目结构

```
src/main/java/com/directive/
├── core/                          # 核心接口和抽象类
│   ├── Directive.java            # 指令接口（策略模式）
│   ├── AbstractDirective.java    # 抽象指令基类（模板方法）
│   ├── DirectiveSchema.java      # Schema 定义
│   ├── ParameterDefinition.java  # 参数定义
│   ├── ParameterType.java        # 参数类型枚举
│   ├── ExecutionContext.java     # 执行上下文（线程安全）
│   ├── ExecutionResult.java      # 执行结果
│   └── DirectiveException.java   # 异常体系
├── renderer/                      # 值渲染引擎
│   ├── ValueRenderer.java        # 渲染器接口
│   └── DefaultValueRenderer.java # 默认实现（使用 SpEL）
├── registry/                      # 注册和工厂
│   ├── DirectiveRegistry.java    # 指令注册表
│   ├── DirectiveFactory.java     # 工厂接口
│   └── DirectiveProvider.java    # SPI 提供者接口
├── orchestration/                 # 编排引擎
│   ├── Orchestrator.java         # 编排执行器
│   ├── OrchestrationConfig.java  # 编排配置
│   ├── DirectiveInstance.java    # 指令实例
│   └── OrchestrationResult.java  # 编排结果
├── directives/                    # 内置指令
│   ├── LogDirective.java         # 日志指令
│   ├── SetDirective.java         # 设置变量指令
│   ├── MathDirective.java        # 数学运算指令
│   └── BuiltInDirectivesProvider.java  # 内置指令提供者
├── examples/                      # 示例代码
│   ├── BasicExample.java         # 基础示例
│   └── CustomDirectiveExample.java # 自定义指令示例
└── DirectiveOrchestrator.java     # 主入口类
```

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.directive</groupId>
    <artifactId>directive-orchestrator</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 基础使用

```java
import com.directive.DirectiveOrchestrator;
import com.directive.orchestration.*;

// 创建编排器（包含所有内置指令）
DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();

// 构建编排配置
OrchestrationConfig config = new OrchestrationConfig();
config.setName("my-workflow");

List<DirectiveInstance> directives = new ArrayList<>();

// 添加指令实例
DirectiveInstance log = new DirectiveInstance();
log.setType("log");
log.setParams(Map.of("message", "Hello World!", "level", "info"));
directives.add(log);

config.setDirectives(directives);

// 执行
OrchestrationResult result = orchestrator.getOrchestrator().execute(config);
System.out.println("Success: " + result.isSuccess());
```

### 3. 使用模板变量

```java
// 设置变量
DirectiveInstance set = new DirectiveInstance();
set.setType("set");
set.setParams(Map.of("name", "userName", "value", "Alice"));
directives.add(set);

// 使用模板变量
DirectiveInstance log = new DirectiveInstance();
log.setType("log");
log.setParams(Map.of("message", "Hello, {{userName}}!"));  // 模板变量
directives.add(log);
```

### 4. 使用 SpEL 表达式

```java
// 数学运算
DirectiveInstance math = new DirectiveInstance();
math.setType("math");
math.setParams(Map.of("operation", "add", "operands", Arrays.asList(10, 20)));
math.setOutput("sum");
directives.add(math);

// 使用表达式访问输出
DirectiveInstance log = new DirectiveInstance();
log.setType("log");
// 访问嵌套属性
log.setParams(Map.of("message", "Result: {{outputs.sum.result}}"));
directives.add(log);
```

### 5. 条件执行

```java
DirectiveInstance set = new DirectiveInstance();
set.setType("set");
set.setParams(Map.of("name", "age", "value", 25));
directives.add(set);

DirectiveInstance log = new DirectiveInstance();
log.setType("log");
log.setParams(Map.of("message", "User is an adult"));
log.setCondition("age >= 18");  // SpEL 条件表达式
directives.add(log);
```

### 6. 并行执行

```java
OrchestrationConfig config = new OrchestrationConfig();
config.setParallel(true);  // 启用并行执行

// 添加多个独立的指令，它们将并行执行
config.setDirectives(directives);
```

## 自定义指令

### 方式一：继承 AbstractDirective

```java
public class MyDirective extends AbstractDirective {

    public MyDirective() {
        super(
            "my-directive",           // 指令名称
            "我的自定义指令",          // 描述
            DirectiveSchema.builder() // Schema 定义
                .requiredString("input", "输入参数")
                .optionalString("format", "格式", "default")
                .build()
        );
    }

    @Override
    protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
        String input = (String) params.get("input");
        String format = (String) params.get("format");

        // 实现业务逻辑
        String result = processInput(input, format);

        // 返回结果
        return Map.of("result", result);
    }

    private String processInput(String input, String format) {
        // 业务逻辑实现
        return input.toUpperCase();
    }
}
```

### 方式二：实现 Directive 接口

```java
public class MyDirective implements Directive {

    @Override
    public String getName() {
        return "my-directive";
    }

    @Override
    public String getDescription() {
        return "我的自定义指令";
    }

    @Override
    public DirectiveSchema getSchema() {
        return DirectiveSchema.builder()
            .requiredString("param1", "参数1")
            .build();
    }

    @Override
    public ExecutionResult execute(Map<String, Object> params, ExecutionContext context) {
        try {
            // 实现逻辑
            Object result = doSomething(params);
            return ExecutionResult.success(result);
        } catch (Exception e) {
            return ExecutionResult.failure(e);
        }
    }
}
```

### 注册自定义指令

```java
// 方法1：直接注册
DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();
orchestrator.getRegistry().register(new MyDirective());

// 方法2：通过 Provider 批量注册
public class MyDirectiveProvider implements DirectiveProvider {
    @Override
    public Collection<Directive> provideDirectives() {
        return Arrays.asList(
            new MyDirective1(),
            new MyDirective2(),
            new MyDirective3()
        );
    }
}

DirectiveOrchestrator orchestrator = DirectiveOrchestrator.builder()
    .addProvider(new MyDirectiveProvider())
    .build();
```

## 扩展性设计

### 1. SPI 机制

通过实现 `DirectiveProvider` 接口提供指令插件：

```java
public class CustomDirectiveProvider implements DirectiveProvider {

    @Override
    public Collection<Directive> provideDirectives() {
        return Arrays.asList(
            new EmailDirective(),
            new DatabaseDirective(),
            new HttpDirective()
        );
    }

    @Override
    public String getProviderName() {
        return "CustomDirectiveProvider";
    }

    @Override
    public int getPriority() {
        return 10; // 优先级，数字越小优先级越高
    }
}
```

### 2. 工厂模式

使用工厂创建指令实例：

```java
public class MyDirectiveFactory implements DirectiveFactory {

    @Override
    public Directive createDirective() {
        return new MyDirective();
    }

    @Override
    public String getDirectiveName() {
        return "my-directive";
    }
}
```

### 3. 自定义渲染器

实现 `ValueRenderer` 接口自定义渲染逻辑：

```java
public class MyValueRenderer implements ValueRenderer {

    @Override
    public Object render(Object value, ExecutionContext context) {
        // 自定义渲染逻辑
        return value;
    }

    @Override
    public String renderString(String template, ExecutionContext context) {
        // 自定义模板渲染
        return template;
    }

    @Override
    public boolean evaluateCondition(String condition, ExecutionContext context) {
        // 自定义条件评估
        return true;
    }
}

// 使用自定义渲染器
DirectiveOrchestrator orchestrator = DirectiveOrchestrator.builder()
    .renderer(new MyValueRenderer())
    .build();
```

### 4. 执行钩子

在 `AbstractDirective` 中提供钩子方法：

```java
public class MyDirective extends AbstractDirective {

    @Override
    protected void beforeExecute(Map<String, Object> params, ExecutionContext context) {
        // 执行前处理
        logger.info("Before execution");
    }

    @Override
    protected Object doExecute(Map<String, Object> params, ExecutionContext context) {
        // 核心逻辑
        return result;
    }

    @Override
    protected void afterExecute(Object result, Map<String, Object> params, ExecutionContext context) {
        // 执行后处理
        logger.info("After execution: {}", result);
    }
}
```

## 内置指令

### log - 打印日志

```java
{
  "type": "log",
  "params": {
    "message": "日志消息",
    "level": "info"  // info | warn | error | debug
  }
}
```

### set - 设置变量

```java
{
  "type": "set",
  "params": {
    "name": "variableName",
    "value": "variableValue"
  }
}
```

### math - 数学运算

```java
{
  "type": "math",
  "params": {
    "operation": "add",  // add | subtract | multiply | divide | power | sqrt
    "operands": [10, 20, 30]
  },
  "output": "result"
}
```

## 从配置文件执行

```java
// workflow.json
{
  "name": "my-workflow",
  "description": "工作流描述",
  "directives": [
    {
      "type": "log",
      "params": {
        "message": "Starting workflow..."
      }
    }
  ]
}

// Java 代码
DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();
OrchestrationResult result = orchestrator.getOrchestrator()
    .executeFromFile("workflow.json");
```

## 运行示例

```bash
# 编译项目
mvn clean compile

# 运行基础示例
mvn exec:java -Dexec.mainClass="com.directive.examples.BasicExample"

# 运行自定义指令示例
mvn exec:java -Dexec.mainClass="com.directive.examples.CustomDirectiveExample"

# 运行测试
mvn test
```

## 设计模式总结

| 模式 | 应用位置 | 作用 |
|------|---------|------|
| 策略模式 | `Directive` 接口 | 每个指令是独立的策略 |
| 模板方法 | `AbstractDirective` | 定义执行流程框架 |
| 工厂模式 | `DirectiveFactory` | 创建指令实例 |
| Builder 模式 | `DirectiveSchema.Builder` | 流畅构建对象 |
| 注册表模式 | `DirectiveRegistry` | 管理指令注册 |
| SPI 机制 | `DirectiveProvider` | 插件化扩展 |

## 优势

1. **高扩展性** - 多种扩展点，易于添加自定义指令
2. **类型安全** - 强类型 Schema 定义和验证
3. **线程安全** - 核心组件都是线程安全的
4. **易于测试** - 接口驱动设计，便于 Mock 和单元测试
5. **可维护性** - 清晰的分层架构和设计模式
6. **性能优化** - 支持并行执行，提高吞吐量

## 许可证

MIT License
