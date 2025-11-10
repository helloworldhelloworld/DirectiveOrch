import { DirectiveRegistry } from './registry';
import { ContextManager } from './context';
import { ValueRenderer } from './renderer';
import {
  OrchestrationConfig,
  DirectiveInstance,
  ExecutionResult,
} from '../types';

/**
 * 编排引擎
 * 负责执行指令序列，支持条件、循环等控制流
 */
export class Orchestrator {
  private registry: DirectiveRegistry;
  private renderer: ValueRenderer;

  constructor(registry: DirectiveRegistry) {
    this.registry = registry;
    this.renderer = new ValueRenderer();
  }

  /**
   * 执行编排配置
   */
  async execute(
    config: OrchestrationConfig,
    initialVariables: Record<string, any> = {}
  ): Promise<ExecutionResult> {
    const contextManager = new ContextManager(initialVariables);

    try {
      if (config.parallel) {
        await this.executeParallel(config.directives, contextManager);
      } else {
        await this.executeSequential(config.directives, contextManager);
      }

      return {
        success: true,
        result: contextManager.getAllOutputs(),
        context: contextManager.getContext(),
      };
    } catch (error) {
      return {
        success: false,
        error: error as Error,
        context: contextManager.getContext(),
      };
    }
  }

  /**
   * 顺序执行指令
   */
  private async executeSequential(
    directives: DirectiveInstance[],
    contextManager: ContextManager
  ): Promise<void> {
    for (const directive of directives) {
      await this.executeDirective(directive, contextManager);
    }
  }

  /**
   * 并行执行指令
   */
  private async executeParallel(
    directives: DirectiveInstance[],
    contextManager: ContextManager
  ): Promise<void> {
    const promises = directives.map(directive =>
      this.executeDirective(directive, contextManager)
    );
    await Promise.all(promises);
  }

  /**
   * 执行单个指令
   */
  private async executeDirective(
    directive: DirectiveInstance,
    contextManager: ContextManager
  ): Promise<any> {
    const context = contextManager.getContext();

    // 检查条件
    if (directive.condition) {
      const shouldExecute = this.renderer.evaluateCondition(directive.condition, context);
      if (!shouldExecute) {
        console.log(`Directive '${directive.type}' skipped due to condition`);
        return;
      }
    }

    // 获取指令定义
    const definition = this.registry.get(directive.type);
    if (!definition) {
      throw new Error(`Directive '${directive.type}' is not registered`);
    }

    // 应用默认参数
    let params = this.registry.applyDefaults(directive.type, directive.params || {});

    // 渲染参数值
    params = this.renderer.render(params, context);

    // 验证参数
    this.registry.validateParams(directive.type, params);

    // 执行指令
    console.log(`Executing directive '${directive.type}' with params:`, params);
    const result = await definition.executor.execute(params, context);

    // 保存输出
    if (directive.output) {
      contextManager.setOutput(directive.output, result);
    }

    return result;
  }

  /**
   * 从配置文件执行
   */
  async executeFromConfig(
    configPath: string,
    initialVariables: Record<string, any> = {}
  ): Promise<ExecutionResult> {
    const fs = await import('fs/promises');
    const configContent = await fs.readFile(configPath, 'utf-8');
    const config: OrchestrationConfig = JSON.parse(configContent);
    return this.execute(config, initialVariables);
  }
}
