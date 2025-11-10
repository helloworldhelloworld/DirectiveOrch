import { DirectiveRegistry, createDirective } from '../core/registry';
import { Orchestrator } from '../core/orchestrator';
import { getBuiltInDirectives } from '../directives';
import { ExecutionContext, OrchestrationConfig } from '../types';

// 自定义指令：发送邮件
const SendEmailDirective = createDirective(
  {
    name: 'send-email',
    description: '发送电子邮件',
    parameters: {
      to: {
        type: 'string',
        description: '收件人邮箱',
        required: true,
      },
      subject: {
        type: 'string',
        description: '邮件主题',
        required: true,
      },
      body: {
        type: 'string',
        description: '邮件内容',
        required: true,
      },
      from: {
        type: 'string',
        description: '发件人邮箱',
        default: 'noreply@example.com',
      },
      attachments: {
        type: 'array',
        description: '附件列表',
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { to, subject, body, from, attachments = [] } = params;

      console.log(`[EMAIL] Sending email to ${to}`);
      console.log(`  From: ${from}`);
      console.log(`  Subject: ${subject}`);
      console.log(`  Body: ${body}`);
      console.log(`  Attachments: ${attachments.length} file(s)`);

      // 模拟发送邮件
      return {
        sent: true,
        to,
        subject,
        messageId: `msg-${Date.now()}`,
        timestamp: new Date().toISOString(),
      };
    },
  }
);

// 自定义指令：数据库查询
const DatabaseQueryDirective = createDirective(
  {
    name: 'db-query',
    description: '执行数据库查询',
    parameters: {
      query: {
        type: 'string',
        description: 'SQL 查询语句',
        required: true,
      },
      database: {
        type: 'string',
        description: '数据库名称',
        default: 'default',
      },
      params: {
        type: 'array',
        description: '查询参数',
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { query, database, params: queryParams = [] } = params;

      console.log(`[DB] Executing query on database '${database}'`);
      console.log(`  Query: ${query}`);
      console.log(`  Params: ${JSON.stringify(queryParams)}`);

      // 模拟数据库查询
      const mockResults = [
        { id: 1, name: 'Alice', age: 30 },
        { id: 2, name: 'Bob', age: 25 },
        { id: 3, name: 'Charlie', age: 35 },
      ];

      return {
        rows: mockResults,
        rowCount: mockResults.length,
        database,
        executedAt: Date.now(),
      };
    },
  }
);

// 自定义指令：文件操作
const FileWriteDirective = createDirective(
  {
    name: 'file-write',
    description: '写入文件',
    parameters: {
      path: {
        type: 'string',
        description: '文件路径',
        required: true,
      },
      content: {
        type: 'string',
        description: '文件内容',
        required: true,
      },
      encoding: {
        type: 'string',
        description: '文件编码',
        default: 'utf8',
      },
      append: {
        type: 'boolean',
        description: '是否追加内容',
        default: false,
      },
    },
  },
  {
    async execute(params: Record<string, any>, context: ExecutionContext) {
      const { path, content, encoding, append } = params;

      console.log(`[FILE] ${append ? 'Appending to' : 'Writing'} file: ${path}`);
      console.log(`  Encoding: ${encoding}`);
      console.log(`  Content length: ${content.length} characters`);

      // 模拟文件写入
      return {
        written: true,
        path,
        bytes: content.length,
        mode: append ? 'append' : 'write',
      };
    },
  }
);

async function main() {
  console.log('=== 自定义指令示例 ===\n');

  // 1. 创建注册表并注册内置指令
  const registry = new DirectiveRegistry();
  registry.registerMany(getBuiltInDirectives());

  // 2. 注册自定义指令
  registry.register(SendEmailDirective);
  registry.register(DatabaseQueryDirective);
  registry.register(FileWriteDirective);

  console.log('已注册指令:', registry.getAllNames().join(', '));
  console.log();

  // 3. 创建编排引擎
  const orchestrator = new Orchestrator(registry);

  // 4. 定义使用自定义指令的工作流
  const config: OrchestrationConfig = {
    name: 'custom-directive-workflow',
    description: '使用自定义指令的工作流示例',
    directives: [
      {
        type: 'log',
        params: {
          message: '开始执行自定义工作流...',
          level: 'info',
        },
      },
      // 查询数据库
      {
        type: 'db-query',
        params: {
          query: 'SELECT * FROM users WHERE age > {{minAge}}',
          database: 'user_db',
          params: [],
        },
        output: 'queryResult',
      },
      // 设置变量
      {
        type: 'set',
        params: {
          name: 'minAge',
          value: '28',
        },
      },
      // 记录查询结果
      {
        type: 'log',
        params: {
          message: 'Found {{output.queryResult.rowCount}} users',
          level: 'info',
        },
      },
      // 写入结果到文件
      {
        type: 'file-write',
        params: {
          path: '/tmp/query-results.json',
          content: '${{JSON.stringify(outputs.queryResult.rows, null, 2)}}',
        },
        output: 'fileWriteResult',
      },
      // 发送通知邮件
      {
        type: 'send-email',
        params: {
          to: 'admin@example.com',
          subject: 'Database Query Completed',
          body: 'Query found {{output.queryResult.rowCount}} records. Results saved to {{output.fileWriteResult.path}}',
          from: 'system@example.com',
        },
        output: 'emailResult',
      },
      // 最终日志
      {
        type: 'log',
        params: {
          message: 'Workflow completed! Email sent with ID: {{output.emailResult.messageId}}',
          level: 'info',
        },
      },
    ],
  };

  // 5. 执行工作流
  const result = await orchestrator.execute(config, {
    minAge: 25,
  });

  // 6. 输出结果
  console.log('\n=== 执行结果 ===');
  console.log('Success:', result.success);
  if (result.success) {
    console.log('\nOutputs:');
    for (const [key, value] of Object.entries(result.result || {})) {
      console.log(`  ${key}:`, value);
    }
  } else {
    console.error('Error:', result.error);
  }
}

main().catch(console.error);
