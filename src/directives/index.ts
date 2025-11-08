import { createDirective } from '../core/registry';
import { DirectiveExecutor, ExecutionContext } from '../types';

/**
 * Log 指令 - 打印日志
 */
export const LogDirective = createDirective(
  {
    name: 'log',
    description: '打印日志信息',
    parameters: {
      message: {
        type: 'string',
        description: '要打印的消息',
        required: true,
      },
      level: {
        type: 'string',
        description: '日志级别',
        enum: ['info', 'warn', 'error', 'debug'],
        default: 'info',
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { message, level } = params;
      const prefix = `[${level.toUpperCase()}]`;
      console.log(`${prefix} ${message}`);
      return { logged: true, message, level };
    },
  }
);

/**
 * Set 指令 - 设置变量
 */
export const SetDirective = createDirective(
  {
    name: 'set',
    description: '设置上下文变量',
    parameters: {
      name: {
        type: 'string',
        description: '变量名',
        required: true,
      },
      value: {
        type: 'string',
        description: '变量值',
        required: true,
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { name, value } = params;
      context.variables[name] = value;
      return { name, value };
    },
  }
);

/**
 * HTTP Request 指令 - 发送 HTTP 请求
 */
export const HttpRequestDirective = createDirective(
  {
    name: 'http',
    description: '发送 HTTP 请求',
    parameters: {
      url: {
        type: 'string',
        description: '请求 URL',
        required: true,
      },
      method: {
        type: 'string',
        description: 'HTTP 方法',
        enum: ['GET', 'POST', 'PUT', 'DELETE', 'PATCH'],
        default: 'GET',
      },
      headers: {
        type: 'object',
        description: '请求头',
      },
      body: {
        type: 'object',
        description: '请求体',
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { url, method, headers, body } = params;

      console.log(`[HTTP] ${method} ${url}`);

      // 模拟 HTTP 请求
      // 在实际应用中，这里应该使用 fetch 或 axios
      const mockResponse = {
        status: 200,
        data: {
          message: 'Mock response',
          url,
          method,
        },
      };

      return mockResponse;
    },
  }
);

/**
 * Transform 指令 - 数据转换
 */
export const TransformDirective = createDirective(
  {
    name: 'transform',
    description: '转换数据',
    parameters: {
      input: {
        type: 'object',
        description: '输入数据',
        required: true,
      },
      mapping: {
        type: 'object',
        description: '字段映射',
        required: true,
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { input, mapping } = params;
      const result: Record<string, any> = {};

      for (const [targetKey, sourceKey] of Object.entries(mapping)) {
        const keys = (sourceKey as string).split('.');
        let value = input;
        for (const key of keys) {
          value = value?.[key];
        }
        result[targetKey] = value;
      }

      return result;
    },
  }
);

/**
 * Condition 指令 - 条件分支
 */
export const ConditionDirective = createDirective(
  {
    name: 'condition',
    description: '条件分支执行',
    parameters: {
      condition: {
        type: 'string',
        description: '条件表达式',
        required: true,
      },
      ifTrue: {
        type: 'string',
        description: '条件为真时的值',
        required: true,
      },
      ifFalse: {
        type: 'string',
        description: '条件为假时的值',
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { condition, ifTrue, ifFalse } = params;
      // condition 已经在编排引擎中评估过了
      return { result: ifTrue || ifFalse };
    },
  }
);

/**
 * Math 指令 - 数学运算
 */
export const MathDirective = createDirective(
  {
    name: 'math',
    description: '执行数学运算',
    parameters: {
      operation: {
        type: 'string',
        description: '运算类型',
        enum: ['add', 'subtract', 'multiply', 'divide', 'power', 'sqrt'],
        required: true,
      },
      operands: {
        type: 'array',
        description: '操作数',
        required: true,
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { operation, operands } = params;
      const numbers = operands.map((x: any) => Number(x));

      let result: number;
      switch (operation) {
        case 'add':
          result = numbers.reduce((a: number, b: number) => a + b, 0);
          break;
        case 'subtract':
          result = numbers.reduce((a: number, b: number) => a - b);
          break;
        case 'multiply':
          result = numbers.reduce((a: number, b: number) => a * b, 1);
          break;
        case 'divide':
          result = numbers.reduce((a: number, b: number) => a / b);
          break;
        case 'power':
          result = Math.pow(numbers[0], numbers[1]);
          break;
        case 'sqrt':
          result = Math.sqrt(numbers[0]);
          break;
        default:
          throw new Error(`Unknown operation: ${operation}`);
      }

      return { result, operation, operands };
    },
  }
);

/**
 * 获取所有内置指令
 */
export function getBuiltInDirectives() {
  return [
    LogDirective,
    SetDirective,
    HttpRequestDirective,
    TransformDirective,
    ConditionDirective,
    MathDirective,
  ];
}
