# 指令格式升级指南

## 新格式说明

系统现在支持新的指令格式，增加了命名空间功能以提高指令的隔离性和可扩展性。

### 新格式结构

```json
{
  "directives": [
    {
      "name": "指令名称",
      "nameSpace": "命名空间（可选）",
      "payload": {
        "参数1": "值1",
        "参数2": "值2"
      },
      "condition": "条件表达式（可选）",
      "output": "输出变量名（可选）"
    }
  ]
}
```

### 字段说明

| 字段 | 类型 | 必需 | 说明 |
|------|------|------|------|
| `name` | String | 是 | 指令名称 |
| `nameSpace` | String | 否 | 命名空间，用于隔离同名指令 |
| `payload` | Object | 是 | 指令参数 |
| `condition` | String | 否 | 条件表达式，控制是否执行 |
| `output` | String | 否 | 输出结果保存到的变量名 |

## 向后兼容性

系统完全向后兼容旧格式，您可以继续使用以下字段：

- `type` 作为 `name` 的别名
- `params` 作为 `payload` 的别名

### 旧格式（仍然支持）

```json
{
  "directives": [
    {
      "type": "log",
      "params": {
        "message": "Hello"
      }
    }
  ]
}
```

### 新格式（推荐）

```json
{
  "directives": [
    {
      "name": "log",
      "payload": {
        "message": "Hello"
      }
    }
  ]
}
```

## 命名空间功能

### 为什么需要命名空间？

命名空间允许您：
1. **隔离同名指令** - 不同模块可以有同名但功能不同的指令
2. **组织指令** - 按功能或模块对指令进行分组
3. **避免冲突** - 多个插件可以注册同名指令而不冲突

### 使用示例

#### 1. 全局指令（无命名空间）

```json
{
  "name": "log",
  "payload": {
    "message": "全局日志"
  }
}
```

#### 2. 命名空间指令

```json
{
  "name": "log",
  "nameSpace": "custom",
  "payload": {
    "message": "自定义日志"
  }
}
```

#### 3. 同时使用全局和命名空间指令

```json
{
  "directives": [
    {
      "name": "process",
      "nameSpace": "module1",
      "payload": {"data": "A"}
    },
    {
      "name": "process",
      "nameSpace": "module2",
      "payload": {"data": "B"}
    },
    {
      "name": "process",
      "payload": {"data": "全局"}
    }
  ]
}
```

## 查找优先级

当执行指令时，系统按以下优先级查找：

1. **带命名空间的指令** - 如果指定了 `nameSpace`，优先查找 `nameSpace:name`
2. **全局指令** - 如果未找到命名空间指令，或未指定命名空间，查找全局指令

### 示例

```java
// 注册指令
registry.register(new LogDirective());  // 全局: "log"
registry.register(new CustomLogDirective(), "custom");  // 命名空间: "custom:log"

// 执行时查找
{
  "name": "log",  // 查找全局 "log"
  "payload": {...}
}

{
  "name": "log",
  "nameSpace": "custom",  // 查找 "custom:log"
  "payload": {...}
}
```

## Java API 使用

### 注册带命名空间的指令

```java
DirectiveRegistry registry = new DirectiveRegistry();

// 注册全局指令
registry.register(new LogDirective());

// 注册命名空间指令
registry.register(new CustomLogDirective(), "custom");

// 批量注册到命名空间
Collection<Directive> directives = Arrays.asList(
    new Directive1(),
    new Directive2()
);
registry.registerAll(directives, "myNamespace");
```

### 创建指令实例

```java
// 方式 1：使用构造函数
DirectiveInstance instance = new DirectiveInstance(
    "log",           // name
    "custom",        // nameSpace
    Map.of(          // payload
        "message", "Hello",
        "level", "info"
    )
);

// 方式 2：使用 setters
DirectiveInstance instance = new DirectiveInstance();
instance.setName("log");
instance.setNameSpace("custom");
instance.setPayload(Map.of("message", "Hello"));
instance.setCondition("age > 18");
instance.setOutput("result");
```

### 获取指令

```java
// 获取全局指令
Optional<Directive> directive = registry.get("log");

// 获取命名空间指令
Optional<Directive> directive = registry.get("log", "custom");

// 获取某个命名空间下的所有指令
Map<String, Directive> namespaceDirectives =
    registry.getDirectivesByNamespace("custom");
```

## 迁移建议

### 从旧格式迁移

**步骤 1：** 逐步替换字段名

```json
// 旧格式
{
  "type": "log",
  "params": {"message": "Hello"}
}

// 新格式
{
  "name": "log",
  "payload": {"message": "Hello"}
}
```

**步骤 2：** 添加命名空间（如果需要）

```json
{
  "name": "log",
  "nameSpace": "myModule",
  "payload": {"message": "Hello"}
}
```

**步骤 3：** 更新指令注册代码

```java
// 如果使用命名空间
registry.register(new MyDirective(), "myModule");
```

## 完整示例

### 配置文件

```json
{
  "name": "complete-example",
  "description": "完整的新格式示例",
  "directives": [
    {
      "name": "log",
      "payload": {
        "message": "开始执行",
        "level": "info"
      }
    },
    {
      "name": "set",
      "nameSpace": "data",
      "payload": {
        "name": "userId",
        "value": "12345"
      },
      "output": "setResult"
    },
    {
      "name": "process",
      "nameSpace": "business",
      "payload": {
        "id": "{{userId}}",
        "action": "create"
      },
      "condition": "userId != null",
      "output": "processResult"
    },
    {
      "name": "log",
      "payload": {
        "message": "处理结果: {{outputs.processResult}}",
        "level": "info"
      }
    }
  ]
}
```

### Java 代码

```java
// 创建编排器
DirectiveOrchestrator orchestrator = DirectiveOrchestrator.createDefault();

// 注册自定义命名空间指令
orchestrator.getRegistry().register(new DataSetDirective(), "data");
orchestrator.getRegistry().register(new BusinessProcessDirective(), "business");

// 执行配置文件
OrchestrationResult result = orchestrator.getOrchestrator()
    .executeFromFile("complete-example.json");

// 检查结果
if (result.isSuccess()) {
    System.out.println("执行成功!");
    System.out.println("输出: " + result.getOutputs());
} else {
    System.out.println("执行失败: " + result.getError().getMessage());
}
```

## 测试示例

运行新格式测试：

```bash
# 运行新格式示例
mvn exec:java -Dexec.mainClass="com.directive.examples.NewFormatExample"

# 从 JSON 配置文件执行
java -cp target/directive-orchestrator-1.0.0.jar \
  com.directive.orchestration.Orchestrator \
  configs/new-format-workflow.json
```

## 常见问题

### Q: 必须使用新格式吗？

A: 不是。旧格式（`type` 和 `params`）完全支持，可以继续使用。

### Q: 如何知道应该使用哪个命名空间？

A: 根据指令的来源和功能：
- 内置指令：无命名空间
- 插件指令：使用插件名作为命名空间
- 业务指令：使用模块名作为命名空间

### Q: 命名空间和全局指令可以混用吗？

A: 可以。同一个配置文件中可以同时使用全局指令和命名空间指令。

### Q: 如何处理命名空间冲突？

A: 系统按优先级查找：命名空间指令优先于全局指令。如果指定了命名空间但未找到，则查找全局指令。

## 总结

新格式的主要优势：

✅ **更清晰的语义** - `name` 比 `type` 更准确
✅ **命名空间支持** - 解决指令冲突问题
✅ **更好的扩展性** - 支持插件化架构
✅ **向后兼容** - 无需立即迁移现有代码
✅ **标准化** - 统一的命名规范

推荐在新项目中使用新格式，现有项目可以逐步迁移。
