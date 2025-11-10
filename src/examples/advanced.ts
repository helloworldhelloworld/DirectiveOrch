import { DirectiveRegistry } from '../core/registry';
import { Orchestrator } from '../core/orchestrator';
import { getBuiltInDirectives } from '../directives';
import { OrchestrationConfig } from '../types';

async function parallelExample() {
  console.log('\n=== 并行执行示例 ===\n');

  const registry = new DirectiveRegistry();
  registry.registerMany(getBuiltInDirectives());
  const orchestrator = new Orchestrator(registry);

  const config: OrchestrationConfig = {
    name: 'parallel-example',
    description: '并行执行多个独立的任务',
    parallel: true, // 启用并行执行
    directives: [
      {
        type: 'http',
        params: {
          url: 'https://api.example.com/users',
          method: 'GET',
        },
        output: 'users',
      },
      {
        type: 'http',
        params: {
          url: 'https://api.example.com/posts',
          method: 'GET',
        },
        output: 'posts',
      },
      {
        type: 'http',
        params: {
          url: 'https://api.example.com/comments',
          method: 'GET',
        },
        output: 'comments',
      },
      {
        type: 'math',
        params: {
          operation: 'multiply',
          operands: [5, 10],
        },
        output: 'calculation',
      },
    ],
  };

  const result = await orchestrator.execute(config);
  console.log('Parallel execution completed:', result.success);
  console.log('Outputs:', Object.keys(result.result || {}));
}

async function conditionalExample() {
  console.log('\n=== 条件执行示例 ===\n');

  const registry = new DirectiveRegistry();
  registry.registerMany(getBuiltInDirectives());
  const orchestrator = new Orchestrator(registry);

  const config: OrchestrationConfig = {
    name: 'conditional-example',
    description: '根据条件执行不同的指令',
    directives: [
      // 设置用户状态
      {
        type: 'set',
        params: {
          name: 'userStatus',
          value: 'premium',
        },
      },
      {
        type: 'set',
        params: {
          name: 'credits',
          value: '150',
        },
      },
      // 只有 premium 用户才执行
      {
        type: 'log',
        params: {
          message: 'Welcome, premium user!',
          level: 'info',
        },
        condition: 'variables.userStatus === "premium"',
      },
      // 只有普通用户才执行
      {
        type: 'log',
        params: {
          message: 'Welcome, regular user!',
          level: 'info',
        },
        condition: 'variables.userStatus === "regular"',
      },
      // 积分大于 100 才执行
      {
        type: 'log',
        params: {
          message: 'You have enough credits: {{credits}}',
          level: 'info',
        },
        condition: 'variables.credits > 100',
      },
      // 积分不足
      {
        type: 'log',
        params: {
          message: 'Insufficient credits',
          level: 'warn',
        },
        condition: 'variables.credits <= 100',
      },
    ],
  };

  const result = await orchestrator.execute(config);
  console.log('Conditional execution completed:', result.success);
}

async function complexWorkflowExample() {
  console.log('\n=== 复杂工作流示例 ===\n');

  const registry = new DirectiveRegistry();
  registry.registerMany(getBuiltInDirectives());
  const orchestrator = new Orchestrator(registry);

  const config: OrchestrationConfig = {
    name: 'complex-workflow',
    description: '复杂的数据处理工作流',
    directives: [
      // 1. 初始化数据
      {
        type: 'log',
        params: {
          message: 'Step 1: Initializing workflow...',
          level: 'info',
        },
      },
      {
        type: 'set',
        params: {
          name: 'baseUrl',
          value: 'https://api.example.com',
        },
      },
      {
        type: 'set',
        params: {
          name: 'apiVersion',
          value: 'v2',
        },
      },
      // 2. 获取用户数据
      {
        type: 'log',
        params: {
          message: 'Step 2: Fetching user data...',
          level: 'info',
        },
      },
      {
        type: 'http',
        params: {
          url: '{{baseUrl}}/{{apiVersion}}/user/profile',
          method: 'GET',
        },
        output: 'userProfile',
      },
      // 3. 转换数据格式
      {
        type: 'log',
        params: {
          message: 'Step 3: Transforming data...',
          level: 'info',
        },
      },
      {
        type: 'transform',
        params: {
          input: '{{output.userProfile.data}}',
          mapping: {
            apiUrl: 'url',
            httpMethod: 'method',
          },
        },
        output: 'processedData',
      },
      // 4. 执行计算
      {
        type: 'log',
        params: {
          message: 'Step 4: Performing calculations...',
          level: 'info',
        },
      },
      {
        type: 'math',
        params: {
          operation: 'power',
          operands: [2, 10],
        },
        output: 'powerResult',
      },
      // 5. 最终输出
      {
        type: 'log',
        params: {
          message: '${{`Workflow completed! Power result: ${outputs.powerResult.result}`}}',
          level: 'info',
        },
      },
      {
        type: 'log',
        params: {
          message: 'Processed data: {{output.processedData}}',
          level: 'debug',
        },
      },
    ],
  };

  const result = await orchestrator.execute(config, {
    environment: 'production',
    timestamp: Date.now(),
  });

  console.log('\nWorkflow completed:', result.success);
  if (result.success) {
    console.log('Final outputs:', Object.keys(result.result || {}));
  }
}

async function main() {
  await parallelExample();
  await conditionalExample();
  await complexWorkflowExample();
}

main().catch(console.error);
