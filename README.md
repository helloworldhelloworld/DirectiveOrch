# DirectiveOrch

基于 Schema 的指令编排系统 - 一个灵活、可扩展的指令执行框架，支持多指令编排、动态值渲染和条件执行。

## 特性

- 🎯 **基于 Schema 定义指令** - 通过 JSON Schema 定义指令参数，支持类型验证和默认值
- 🔄 **动态值渲染** - 支持模板变量 `{{variable}}` 和表达式 `${{expression}}`
- 📝 **声明式配置** - 通过配置文件或对象定义工作流，无需硬编码
- 🔀 **多种执行模式** - 支持顺序执行、并行执行和条件执行
- 🧩 **可扩展架构** - 轻松注册自定义指令，扩展系统功能
- 🎨 **上下文管理** - 指令间共享变量和输出，构建复杂工作流
- ✅ **类型安全** - 完整的 TypeScript 类型定义
- 🧪 **测试覆盖** - 包含完整的单元测试

## 安装

```bash
npm install
```

## 快速开始

### 1. 基础使用

```typescript
import { DirectiveRegistry, Orchestrator, createDirective } from 'directive-orch';

// 创建指令注册表
const registry = new DirectiveRegistry();

// 注册自定义指令
const logDirective = createDirective(
  {
    name: 'log',
    description: '打印日志',
    parameters: {
      message: { type: 'string', required: true },
      level: { type: 'string', default: 'info' },
    },
  },
  {
    async execute(params, context) {
      console.log(`[${params.level}] ${params.message}`);
      return { logged: true };
    },
  }
);

registry.register(logDirective);

// 创建编排引擎
const orchestrator = new Orchestrator(registry);

// 定义工作流
const config = {
  name: 'hello-world',
  directives: [
    {
      type: 'log',
      params: {
        message: 'Hello, DirectiveOrch!',
        level: 'info',
      },
    },
  ],
};

// 执行
const result = await orchestrator.execute(config);
console.log('Success:', result.success);
```

### 2. 使用模板变量

```typescript
const config = {
  name: 'template-example',
  directives: [
    {
      type: 'set',
      params: {
        name: 'userName',
        value: 'Alice',
      },
    },
    {
      type: 'log',
      params: {
        message: 'Hello, {{userName}}!', // 模板变量
      },
    },
  ],
};
```

### 3. 使用表达式

```typescript
const config = {
  name: 'expression-example',
  directives: [
    {
      type: 'math',
      params: {
        operation: 'add',
        operands: [10, 20],
      },
      output: 'sum',
    },
    {
      type: 'log',
      params: {
        // 表达式求值
        message: '${{`Result: ${outputs.sum.result * 2}`}}',
      },
    },
  ],
};
```

### 4. 条件执行

```typescript
const config = {
  name: 'conditional-example',
  directives: [
    {
      type: 'set',
      params: {
        name: 'age',
        value: '25',
      },
    },
    {
      type: 'log',
      params: {
        message: 'User is an adult',
      },
      condition: 'variables.age >= 18', // 条件表达式
    },
  ],
};
```

### 5. 并行执行

```typescript
const config = {
  name: 'parallel-example',
  parallel: true, // 启用并行执行
  directives: [
    {
      type: 'http',
      params: { url: 'https://api.example.com/users' },
      output: 'users',
    },
    {
      type: 'http',
      params: { url: 'https://api.example.com/posts' },
      output: 'posts',
    },
  ],
};
```

## 核心概念

### 指令 (Directive)

指令是系统的基本执行单元，由两部分组成：

1. **Schema** - 定义指令的参数结构
2. **Executor** - 实现指令的执行逻辑

```typescript
const directive = createDirective(
  {
    name: 'my-directive',
    description: '我的自定义指令',
    parameters: {
      param1: {
        type: 'string',
        description: '参数描述',
        required: true,
      },
      param2: {
        type: 'number',
        default: 0,
      },
    },
  },
  {
    async execute(params, context) {
      // 执行逻辑
      return { result: 'success' };
    },
  }
);
```

### 上下文 (Context)

上下文在整个工作流执行过程中保持状态：

- **variables** - 存储变量，可在指令间共享
- **outputs** - 存储指令的输出结果

```typescript
// 访问变量
{{variableName}}
{{context.variableName}}

// 访问输出
{{output.outputName}}
{{outputs.outputName.field}}
```

### 值渲染 (Value Rendering)

支持三种渲染方式：

1. **模板变量** - `{{variable}}`
2. **表达式** - `${{expression}}`
3. **嵌套访问** - `{{nested.field}}`

```typescript
// 模板变量
"Hello {{userName}}"

// 表达式
"${{variables.age > 18 ? 'adult' : 'minor'}}"

// 嵌套访问
"{{output.httpResponse.data.message}}"
```

## 内置指令

系统提供以下内置指令：

### log - 打印日志

```typescript
{
  type: 'log',
  params: {
    message: 'Log message',
    level: 'info' // info | warn | error | debug
  }
}
```

### set - 设置变量

```typescript
{
  type: 'set',
  params: {
    name: 'variableName',
    value: 'variableValue'
  }
}
```

### http - HTTP 请求

```typescript
{
  type: 'http',
  params: {
    url: 'https://api.example.com/data',
    method: 'GET', // GET | POST | PUT | DELETE | PATCH
    headers: {},
    body: {}
  },
  output: 'response'
}
```

### math - 数学运算

```typescript
{
  type: 'math',
  params: {
    operation: 'add', // add | subtract | multiply | divide | power | sqrt
    operands: [10, 20]
  },
  output: 'result'
}
```

### transform - 数据转换

```typescript
{
  type: 'transform',
  params: {
    input: '{{output.httpResponse.data}}',
    mapping: {
      targetField1: 'sourceField1',
      targetField2: 'nested.sourceField2'
    }
  },
  output: 'transformed'
}
```

## 高级用法

### 自定义指令

```typescript
import { createDirective } from 'directive-orch';

const sendEmailDirective = createDirective(
  {
    name: 'send-email',
    parameters: {
      to: { type: 'string', required: true },
      subject: { type: 'string', required: true },
      body: { type: 'string', required: true },
    },
  },
  {
    async execute(params, context) {
      // 实现邮件发送逻辑
      await sendEmail(params);
      return { sent: true, messageId: 'msg-123' };
    },
  }
);

registry.register(sendEmailDirective);
```

### 从配置文件执行

```typescript
// 创建配置文件 workflow.json
{
  "name": "my-workflow",
  "directives": [
    {
      "type": "log",
      "params": {
        "message": "Starting workflow..."
      }
    }
  ]
}

// 执行配置文件
const result = await orchestrator.executeFromConfig('./workflow.json', {
  initialVariable: 'value'
});
```

### 复杂工作流示例

```typescript
const workflow = {
  name: 'user-processing',
  directives: [
    // 1. 获取用户数据
    {
      type: 'http',
      params: {
        url: 'https://api.example.com/users/{{userId}}',
      },
      output: 'userData',
    },
    // 2. 验证用户状态
    {
      type: 'log',
      params: {
        message: 'User is active',
      },
      condition: 'outputs.userData.data.status === "active"',
    },
    // 3. 转换数据格式
    {
      type: 'transform',
      params: {
        input: '{{output.userData.data}}',
        mapping: {
          id: 'id',
          name: 'profile.name',
          email: 'profile.email',
        },
      },
      output: 'processedUser',
    },
    // 4. 发送通知
    {
      type: 'send-email',
      params: {
        to: '{{output.processedUser.email}}',
        subject: 'Welcome!',
        body: 'Hello {{output.processedUser.name}}',
      },
      condition: 'outputs.processedUser.email !== null',
    },
  ],
};
```

## 运行示例

```bash
# 基础示例
npm run dev

# 构建项目
npm run build

# 运行测试
npm test
```

## 项目结构

```
DirectiveOrch/
├── src/
│   ├── core/              # 核心组件
│   │   ├── context.ts     # 上下文管理器
│   │   ├── orchestrator.ts # 编排引擎
│   │   ├── registry.ts    # 指令注册表
│   │   └── renderer.ts    # 值渲染引擎
│   ├── directives/        # 内置指令
│   │   └── index.ts
│   ├── types/             # 类型定义
│   │   └── index.ts
│   ├── examples/          # 示例代码
│   │   ├── basic.ts
│   │   ├── advanced.ts
│   │   ├── config-file.ts
│   │   └── custom-directive.ts
│   └── __tests__/         # 测试文件
│       ├── renderer.test.ts
│       └── orchestrator.test.ts
├── configs/               # 配置文件示例
│   └── example-workflow.json
├── package.json
├── tsconfig.json
└── README.md
```

## API 文档

### DirectiveRegistry

```typescript
class DirectiveRegistry {
  register(definition: DirectiveDefinition): void;
  registerMany(definitions: DirectiveDefinition[]): void;
  get(name: string): DirectiveDefinition | undefined;
  has(name: string): boolean;
  getAllNames(): string[];
}
```

### Orchestrator

```typescript
class Orchestrator {
  constructor(registry: DirectiveRegistry);
  execute(config: OrchestrationConfig, initialVariables?: Record<string, any>): Promise<ExecutionResult>;
  executeFromConfig(configPath: string, initialVariables?: Record<string, any>): Promise<ExecutionResult>;
}
```

### ValueRenderer

```typescript
class ValueRenderer {
  render(value: any, context: ExecutionContext): any;
  evaluateCondition(condition: string, context: ExecutionContext): boolean;
}
```

## 贡献

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT
