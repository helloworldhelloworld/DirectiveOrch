import * as path from 'path';
import { DirectiveRegistry } from '../core/registry';
import { Orchestrator } from '../core/orchestrator';
import { getBuiltInDirectives } from '../directives';

async function main() {
  console.log('=== 从配置文件执行工作流 ===\n');

  // 1. 创建并配置注册表
  const registry = new DirectiveRegistry();
  registry.registerMany(getBuiltInDirectives());

  // 2. 创建编排引擎
  const orchestrator = new Orchestrator(registry);

  // 3. 从配置文件执行
  const configPath = path.join(__dirname, '../../configs/example-workflow.json');
  console.log(`Loading config from: ${configPath}\n`);

  const result = await orchestrator.executeFromConfig(configPath, {
    environment: 'staging',
    executedAt: new Date().toISOString(),
  });

  // 4. 输出结果
  console.log('\n=== 执行结果 ===');
  console.log('Success:', result.success);
  if (result.success) {
    console.log('\nOutputs:');
    console.log(JSON.stringify(result.result, null, 2));

    console.log('\nContext Variables:');
    console.log(JSON.stringify(result.context.variables, null, 2));
  } else {
    console.error('Error:', result.error?.message);
    console.error(result.error?.stack);
  }
}

main().catch(console.error);
