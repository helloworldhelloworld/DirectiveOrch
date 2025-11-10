/**
 * 指令参数 Schema 定义
 */
export interface ParameterSchema {
  type: 'string' | 'number' | 'boolean' | 'array' | 'object';
  description?: string;
  required?: boolean;
  default?: any;
  enum?: any[];
  properties?: Record<string, ParameterSchema>;
  items?: ParameterSchema;
}

/**
 * 指令 Schema 定义
 */
export interface DirectiveSchema {
  name: string;
  description?: string;
  parameters: Record<string, ParameterSchema>;
}

/**
 * 指令实例定义
 */
export interface DirectiveInstance {
  type: string;
  params?: Record<string, any>;
  condition?: string; // 条件表达式
  output?: string; // 输出变量名
}

/**
 * 编排配置
 */
export interface OrchestrationConfig {
  name: string;
  description?: string;
  directives: DirectiveInstance[];
  parallel?: boolean; // 是否并行执行
}

/**
 * 执行上下文
 */
export interface ExecutionContext {
  variables: Record<string, any>;
  outputs: Record<string, any>;
}

/**
 * 指令执行器接口
 */
export interface DirectiveExecutor {
  execute(params: Record<string, any>, context: ExecutionContext): Promise<any>;
}

/**
 * 指令定义
 */
export interface DirectiveDefinition {
  schema: DirectiveSchema;
  executor: DirectiveExecutor;
}

/**
 * 执行结果
 */
export interface ExecutionResult {
  success: boolean;
  result?: any;
  error?: Error;
  context: ExecutionContext;
}
