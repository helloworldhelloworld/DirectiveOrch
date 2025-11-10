import { ExecutionContext } from '../types';

/**
 * 值渲染引擎
 * 支持模板变量和表达式求值
 */
export class ValueRenderer {
  /**
   * 渲染值，支持以下格式：
   * - {{variable}} - 从上下文获取变量
   * - {{context.variable}} - 从上下文获取变量
   * - {{output.variable}} - 从输出中获取变量
   * - ${{expression}} - 表达式求值
   */
  render(value: any, context: ExecutionContext): any {
    if (typeof value === 'string') {
      return this.renderString(value, context);
    } else if (Array.isArray(value)) {
      return value.map(item => this.render(item, context));
    } else if (typeof value === 'object' && value !== null) {
      const result: Record<string, any> = {};
      for (const [key, val] of Object.entries(value)) {
        result[key] = this.render(val, context);
      }
      return result;
    }
    return value;
  }

  /**
   * 渲染字符串
   */
  private renderString(str: string, context: ExecutionContext): any {
    // 处理表达式 ${{expression}}
    if (str.startsWith('${{') && str.endsWith('}}')) {
      const expression = str.slice(3, -2).trim();
      return this.evaluateExpression(expression, context);
    }

    // 处理模板变量 {{variable}}
    const templateRegex = /\{\{([^}]+)\}\}/g;
    let hasTemplate = false;
    const rendered = str.replace(templateRegex, (match, path) => {
      hasTemplate = true;
      const value = this.resolveValue(path.trim(), context);
      return value !== undefined ? String(value) : match;
    });

    // 如果整个字符串是一个模板变量，返回原始类型
    if (str.match(/^\{\{[^}]+\}\}$/) && hasTemplate) {
      const path = str.slice(2, -2).trim();
      return this.resolveValue(path, context);
    }

    return rendered;
  }

  /**
   * 从上下文中解析值
   */
  private resolveValue(path: string, context: ExecutionContext): any {
    const parts = path.split('.');

    // 处理 context.xxx 和 output.xxx
    if (parts[0] === 'context' || parts[0] === 'variables') {
      return this.getNestedValue(context.variables, parts.slice(1));
    } else if (parts[0] === 'output' || parts[0] === 'outputs') {
      return this.getNestedValue(context.outputs, parts.slice(1));
    }

    // 默认从 variables 中查找
    const varValue = this.getNestedValue(context.variables, parts);
    if (varValue !== undefined) {
      return varValue;
    }

    // 从 outputs 中查找
    return this.getNestedValue(context.outputs, parts);
  }

  /**
   * 获取嵌套对象的值
   */
  private getNestedValue(obj: any, path: string[]): any {
    let current = obj;
    for (const key of path) {
      if (current === null || current === undefined) {
        return undefined;
      }
      current = current[key];
    }
    return current;
  }

  /**
   * 表达式求值
   * 支持简单的 JavaScript 表达式
   */
  private evaluateExpression(expression: string, context: ExecutionContext): any {
    try {
      // 创建一个安全的求值环境
      const func = new Function(
        'context',
        'variables',
        'outputs',
        `
        'use strict';
        const { variables: vars = {}, outputs: outs = {} } = { variables, outputs };
        return (${expression});
        `
      );

      return func(context, context.variables, context.outputs);
    } catch (error) {
      console.error(`Expression evaluation failed: ${expression}`, error);
      throw new Error(`Failed to evaluate expression: ${expression}`);
    }
  }

  /**
   * 评估条件表达式
   */
  evaluateCondition(condition: string, context: ExecutionContext): boolean {
    if (!condition) {
      return true;
    }

    try {
      const result = this.evaluateExpression(condition, context);
      return Boolean(result);
    } catch (error) {
      console.error(`Condition evaluation failed: ${condition}`, error);
      return false;
    }
  }
}
