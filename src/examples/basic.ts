import { DirectiveRegistry } from '../core/registry';
import { Orchestrator } from '../core/orchestrator';
import { getBuiltInDirectives } from '../directives';
import { OrchestrationConfig } from '../types';

async function main() {
  // 1. 创建指令注册表
  const registry = new DirectiveRegistry();

  // 2. 注册内置指令
  const builtInDirectives = getBuiltInDirectives();
  registry.registerMany(builtInDirectives);

  // 3. 创建编排引擎
  const orchestrator = new Orchestrator(registry);

  // 4. 定义编排配置
  const config: OrchestrationConfig = {
    name: 'basic-example',
    description: '基础示例：演示变量、条件和数据转换',
    directives: [
      // 设置变量
      {
        type: 'set',
        params: {
          name: 'userName',
          value: 'Alice',
        },
        output: 'setResult',
      },
      // 打印欢迎消息（使用模板变量）
      {
        type: 'log',
        params: {
          message: 'Hello, {{userName}}!',
          level: 'info',
        },
      },
      // 数学运算
      {
        type: 'math',
        params: {
          operation: 'add',
          operands: [10, 20, 30],
        },
        output: 'mathResult',
      },
      // 打印计算结果（使用表达式）
      {
        type: 'log',
        params: {
          message: 'Math result: {{output.mathResult.result}}',
          level: 'info',
        },
      },
      // 模拟 HTTP 请求
      {
        type: 'http',
        params: {
          url: 'https://api.example.com/users/{{userName}}',
          method: 'GET',
        },
        output: 'httpResponse',
      },
      // 数据转换
      {
        type: 'transform',
        params: {
          input: '{{output.httpResponse.data}}',
          mapping: {
            requestUrl: 'url',
            requestMethod: 'method',
          },
        },
        output: 'transformedData',
      },
      // 打印转换后的数据
      {
        type: 'log',
        params: {
          message: 'Transformed data: {{output.transformedData}}',
          level: 'debug',
        },
      },
      // 条件执行示例
      {
        type: 'set',
        params: {
          name: 'age',
          value: '25',
        },
      },
      // 只在 age > 18 时执行
      {
        type: 'log',
        params: {
          message: '{{userName}} is an adult',
          level: 'info',
        },
        condition: 'variables.age > 18',
      },
      // 使用表达式计算
      {
        type: 'log',
        params: {
          message: '${{`Total: ${outputs.mathResult.result * 2}`}}',
          level: 'info',
        },
      },
    ],
  };

  // 5. 执行编排
  console.log('=== 开始执行编排 ===\n');
  const result = await orchestrator.execute(config, {
    environment: 'development',
  });

  // 6. 输出结果
  console.log('\n=== 执行结果 ===');
  console.log('Success:', result.success);
  if (result.success) {
    console.log('Outputs:', JSON.stringify(result.result, null, 2));
  } else {
    console.error('Error:', result.error);
  }
}

main().catch(console.error);
