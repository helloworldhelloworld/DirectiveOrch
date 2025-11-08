import { DirectiveDefinition, DirectiveSchema, DirectiveExecutor, ParameterSchema } from '../types';

/**
 * 指令注册表
 * 管理所有可用的指令
 */
export class DirectiveRegistry {
  private directives: Map<string, DirectiveDefinition> = new Map();

  /**
   * 注册指令
   */
  register(definition: DirectiveDefinition): void {
    const name = definition.schema.name;
    if (this.directives.has(name)) {
      throw new Error(`Directive '${name}' is already registered`);
    }
    this.directives.set(name, definition);
  }

  /**
   * 批量注册指令
   */
  registerMany(definitions: DirectiveDefinition[]): void {
    for (const definition of definitions) {
      this.register(definition);
    }
  }

  /**
   * 注销指令
   */
  unregister(name: string): boolean {
    return this.directives.delete(name);
  }

  /**
   * 获取指令定义
   */
  get(name: string): DirectiveDefinition | undefined {
    return this.directives.get(name);
  }

  /**
   * 检查指令是否存在
   */
  has(name: string): boolean {
    return this.directives.has(name);
  }

  /**
   * 获取所有已注册的指令名称
   */
  getAllNames(): string[] {
    return Array.from(this.directives.keys());
  }

  /**
   * 获取所有指令的 Schema
   */
  getAllSchemas(): DirectiveSchema[] {
    return Array.from(this.directives.values()).map(def => def.schema);
  }

  /**
   * 验证参数是否符合 Schema
   */
  validateParams(directiveName: string, params: Record<string, any>): void {
    const definition = this.get(directiveName);
    if (!definition) {
      throw new Error(`Directive '${directiveName}' is not registered`);
    }

    const { parameters } = definition.schema;

    // 检查必需参数
    for (const [paramName, paramSchema] of Object.entries(parameters)) {
      if (paramSchema.required && !(paramName in params)) {
        throw new Error(
          `Missing required parameter '${paramName}' for directive '${directiveName}'`
        );
      }
    }

    // 验证参数类型
    for (const [paramName, value] of Object.entries(params)) {
      const paramSchema = parameters[paramName];
      if (!paramSchema) {
        console.warn(`Unknown parameter '${paramName}' for directive '${directiveName}'`);
        continue;
      }

      this.validateParamType(directiveName, paramName, value, paramSchema);
    }
  }

  /**
   * 验证参数类型
   */
  private validateParamType(
    directiveName: string,
    paramName: string,
    value: any,
    schema: ParameterSchema
  ): void {
    const actualType = Array.isArray(value) ? 'array' : typeof value;

    // 允许模板变量和表达式跳过类型检查
    if (typeof value === 'string' && (value.includes('{{') || value.startsWith('${{'))) {
      return;
    }

    if (schema.type === 'array' && !Array.isArray(value)) {
      throw new Error(
        `Parameter '${paramName}' of directive '${directiveName}' expects array, got ${actualType}`
      );
    }

    if (schema.type === 'object' && (typeof value !== 'object' || Array.isArray(value) || value === null)) {
      throw new Error(
        `Parameter '${paramName}' of directive '${directiveName}' expects object, got ${actualType}`
      );
    }

    if (schema.type !== 'array' && schema.type !== 'object' && schema.type !== actualType) {
      // 允许 number 和 string 之间的转换
      if (!(schema.type === 'number' && actualType === 'string' && !isNaN(Number(value)))) {
        throw new Error(
          `Parameter '${paramName}' of directive '${directiveName}' expects ${schema.type}, got ${actualType}`
        );
      }
    }

    // 验证枚举值
    if (schema.enum && !schema.enum.includes(value)) {
      throw new Error(
        `Parameter '${paramName}' of directive '${directiveName}' must be one of [${schema.enum.join(', ')}], got ${value}`
      );
    }
  }

  /**
   * 应用默认参数
   */
  applyDefaults(directiveName: string, params: Record<string, any>): Record<string, any> {
    const definition = this.get(directiveName);
    if (!definition) {
      return params;
    }

    const result = { ...params };
    for (const [paramName, paramSchema] of Object.entries(definition.schema.parameters)) {
      if (!(paramName in result) && paramSchema.default !== undefined) {
        result[paramName] = paramSchema.default;
      }
    }

    return result;
  }
}

/**
 * 创建指令定义的辅助函数
 */
export function createDirective(
  schema: DirectiveSchema,
  executor: DirectiveExecutor
): DirectiveDefinition {
  return { schema, executor };
}
