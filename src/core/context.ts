import { ExecutionContext } from '../types';

/**
 * 上下文管理器
 * 管理执行过程中的变量和输出
 */
export class ContextManager {
  private context: ExecutionContext;

  constructor(initialVariables: Record<string, any> = {}) {
    this.context = {
      variables: { ...initialVariables },
      outputs: {},
    };
  }

  /**
   * 获取上下文
   */
  getContext(): ExecutionContext {
    return this.context;
  }

  /**
   * 设置变量
   */
  setVariable(name: string, value: any): void {
    this.context.variables[name] = value;
  }

  /**
   * 获取变量
   */
  getVariable(name: string): any {
    return this.context.variables[name];
  }

  /**
   * 批量设置变量
   */
  setVariables(variables: Record<string, any>): void {
    Object.assign(this.context.variables, variables);
  }

  /**
   * 设置输出
   */
  setOutput(name: string, value: any): void {
    this.context.outputs[name] = value;
  }

  /**
   * 获取输出
   */
  getOutput(name: string): any {
    return this.context.outputs[name];
  }

  /**
   * 获取所有输出
   */
  getAllOutputs(): Record<string, any> {
    return { ...this.context.outputs };
  }

  /**
   * 清空上下文
   */
  clear(): void {
    this.context.variables = {};
    this.context.outputs = {};
  }

  /**
   * 创建子上下文（用于嵌套执行）
   */
  createChildContext(): ContextManager {
    const child = new ContextManager();
    child.context = {
      variables: { ...this.context.variables },
      outputs: { ...this.context.outputs },
    };
    return child;
  }

  /**
   * 合并子上下文的输出
   */
  mergeChildOutputs(child: ContextManager): void {
    Object.assign(this.context.outputs, child.context.outputs);
  }
}
