import { DirectiveRegistry, createDirective } from '../core/registry';
import { Orchestrator } from '../core/orchestrator';
import { OrchestrationConfig, ExecutionContext } from '../types';

describe('Orchestrator', () => {
  let registry: DirectiveRegistry;
  let orchestrator: Orchestrator;

  beforeEach(() => {
    registry = new DirectiveRegistry();

    // 注册测试指令
    const setDirective = createDirective(
      {
        name: 'test-set',
        parameters: {
          key: { type: 'string', required: true },
          value: { type: 'string', required: true },
        },
      },
      {
        async execute(params, context) {
          context.variables[params.key] = params.value;
          return { key: params.key, value: params.value };
        },
      }
    );

    const addDirective = createDirective(
      {
        name: 'test-add',
        parameters: {
          a: { type: 'number', required: true },
          b: { type: 'number', required: true },
        },
      },
      {
        async execute(params) {
          return { result: params.a + params.b };
        },
      }
    );

    registry.register(setDirective);
    registry.register(addDirective);

    orchestrator = new Orchestrator(registry);
  });

  describe('顺序执行', () => {
    test('应该按顺序执行指令', async () => {
      const config: OrchestrationConfig = {
        name: 'test-sequential',
        directives: [
          {
            type: 'test-set',
            params: { key: 'x', value: '10' },
            output: 'result1',
          },
          {
            type: 'test-set',
            params: { key: 'y', value: '20' },
            output: 'result2',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.context.variables.x).toBe('10');
      expect(result.context.variables.y).toBe('20');
      expect(result.result?.result1).toEqual({ key: 'x', value: '10' });
      expect(result.result?.result2).toEqual({ key: 'y', value: '20' });
    });

    test('应该支持变量引用', async () => {
      const config: OrchestrationConfig = {
        name: 'test-variable-reference',
        directives: [
          {
            type: 'test-set',
            params: { key: 'name', value: 'Alice' },
          },
          {
            type: 'test-set',
            params: { key: 'greeting', value: 'Hello {{name}}' },
            output: 'greetingResult',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.result?.greetingResult.value).toBe('Hello Alice');
    });

    test('应该支持输出引用', async () => {
      const config: OrchestrationConfig = {
        name: 'test-output-reference',
        directives: [
          {
            type: 'test-add',
            params: { a: 5, b: 10 },
            output: 'sum1',
          },
          {
            type: 'test-add',
            params: { a: '{{output.sum1.result}}', b: 5 },
            output: 'sum2',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.result?.sum1.result).toBe(15);
      expect(result.result?.sum2.result).toBe(20);
    });
  });

  describe('条件执行', () => {
    test('应该执行满足条件的指令', async () => {
      const config: OrchestrationConfig = {
        name: 'test-condition-true',
        directives: [
          {
            type: 'test-set',
            params: { key: 'result', value: 'executed' },
            condition: '1 === 1',
            output: 'conditionalResult',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.result?.conditionalResult).toBeDefined();
    });

    test('应该跳过不满足条件的指令', async () => {
      const config: OrchestrationConfig = {
        name: 'test-condition-false',
        directives: [
          {
            type: 'test-set',
            params: { key: 'result', value: 'executed' },
            condition: '1 === 2',
            output: 'conditionalResult',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.result?.conditionalResult).toBeUndefined();
    });

    test('应该支持基于变量的条件', async () => {
      const config: OrchestrationConfig = {
        name: 'test-variable-condition',
        directives: [
          {
            type: 'test-set',
            params: { key: 'status', value: 'active' },
          },
          {
            type: 'test-set',
            params: { key: 'message', value: 'Status is active' },
            condition: 'variables.status === "active"',
            output: 'messageResult',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.result?.messageResult).toBeDefined();
    });
  });

  describe('初始变量', () => {
    test('应该使用初始变量', async () => {
      const config: OrchestrationConfig = {
        name: 'test-initial-vars',
        directives: [
          {
            type: 'test-set',
            params: { key: 'fullName', value: '{{firstName}} {{lastName}}' },
            output: 'result',
          },
        ],
      };

      const result = await orchestrator.execute(config, {
        firstName: 'John',
        lastName: 'Doe',
      });

      expect(result.success).toBe(true);
      expect(result.result?.result.value).toBe('John Doe');
    });
  });

  describe('错误处理', () => {
    test('应该处理未注册的指令', async () => {
      const config: OrchestrationConfig = {
        name: 'test-unknown-directive',
        directives: [
          {
            type: 'unknown-directive',
            params: {},
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(false);
      expect(result.error).toBeDefined();
      expect(result.error?.message).toContain('not registered');
    });

    test('应该处理参数验证错误', async () => {
      const config: OrchestrationConfig = {
        name: 'test-validation-error',
        directives: [
          {
            type: 'test-add',
            params: { a: 5 }, // 缺少必需参数 b
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(false);
      expect(result.error).toBeDefined();
    });
  });

  describe('并行执行', () => {
    test('应该并行执行指令', async () => {
      const config: OrchestrationConfig = {
        name: 'test-parallel',
        parallel: true,
        directives: [
          {
            type: 'test-add',
            params: { a: 1, b: 2 },
            output: 'result1',
          },
          {
            type: 'test-add',
            params: { a: 3, b: 4 },
            output: 'result2',
          },
          {
            type: 'test-add',
            params: { a: 5, b: 6 },
            output: 'result3',
          },
        ],
      };

      const result = await orchestrator.execute(config);

      expect(result.success).toBe(true);
      expect(result.result?.result1.result).toBe(3);
      expect(result.result?.result2.result).toBe(7);
      expect(result.result?.result3.result).toBe(11);
    });
  });
});
