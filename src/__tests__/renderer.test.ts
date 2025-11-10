import { ValueRenderer } from '../core/renderer';
import { ExecutionContext } from '../types';

describe('ValueRenderer', () => {
  let renderer: ValueRenderer;
  let context: ExecutionContext;

  beforeEach(() => {
    renderer = new ValueRenderer();
    context = {
      variables: {
        name: 'Alice',
        age: 30,
        nested: {
          city: 'Shanghai',
          country: 'China',
        },
      },
      outputs: {
        result1: { value: 42 },
        result2: 'success',
      },
    };
  });

  describe('模板变量渲染', () => {
    test('应该渲染简单变量', () => {
      const result = renderer.render('Hello {{name}}!', context);
      expect(result).toBe('Hello Alice!');
    });

    test('应该渲染嵌套变量', () => {
      const result = renderer.render('City: {{nested.city}}', context);
      expect(result).toBe('City: Shanghai');
    });

    test('应该渲染输出变量', () => {
      const result = renderer.render('Result: {{output.result2}}', context);
      expect(result).toBe('Result: success');
    });

    test('应该处理整个字符串为变量的情况，返回原始类型', () => {
      const result = renderer.render('{{age}}', context);
      expect(result).toBe(30);
      expect(typeof result).toBe('number');
    });

    test('应该处理对象中的变量', () => {
      const input = {
        greeting: 'Hello {{name}}',
        location: '{{nested.city}}',
      };
      const result = renderer.render(input, context);
      expect(result).toEqual({
        greeting: 'Hello Alice',
        location: 'Shanghai',
      });
    });

    test('应该处理数组中的变量', () => {
      const input = ['{{name}}', '{{nested.city}}', 'static'];
      const result = renderer.render(input, context);
      expect(result).toEqual(['Alice', 'Shanghai', 'static']);
    });
  });

  describe('表达式求值', () => {
    test('应该计算简单表达式', () => {
      const result = renderer.render('${{1 + 2}}', context);
      expect(result).toBe(3);
    });

    test('应该访问上下文变量', () => {
      const result = renderer.render('${{variables.age * 2}}', context);
      expect(result).toBe(60);
    });

    test('应该访问输出变量', () => {
      const result = renderer.render('${{outputs.result1.value + 8}}', context);
      expect(result).toBe(50);
    });

    test('应该支持字符串模板', () => {
      const result = renderer.render('${{`Hello ${variables.name}!`}}', context);
      expect(result).toBe('Hello Alice!');
    });

    test('应该支持复杂表达式', () => {
      const result = renderer.render(
        '${{variables.age > 18 ? "adult" : "minor"}}',
        context
      );
      expect(result).toBe('adult');
    });
  });

  describe('条件求值', () => {
    test('应该正确评估真条件', () => {
      const result = renderer.evaluateCondition('variables.age > 18', context);
      expect(result).toBe(true);
    });

    test('应该正确评估假条件', () => {
      const result = renderer.evaluateCondition('variables.age < 18', context);
      expect(result).toBe(false);
    });

    test('应该处理字符串比较', () => {
      const result = renderer.evaluateCondition(
        'variables.name === "Alice"',
        context
      );
      expect(result).toBe(true);
    });

    test('应该处理逻辑运算', () => {
      const result = renderer.evaluateCondition(
        'variables.age > 18 && variables.name === "Alice"',
        context
      );
      expect(result).toBe(true);
    });

    test('空条件应该返回 true', () => {
      const result = renderer.evaluateCondition('', context);
      expect(result).toBe(true);
    });
  });

  describe('边缘情况', () => {
    test('应该处理未定义的变量', () => {
      const result = renderer.render('{{undefined_var}}', context);
      expect(result).toBe('{{undefined_var}}');
    });

    test('应该处理 null 值', () => {
      context.variables.nullValue = null;
      const result = renderer.render('{{nullValue}}', context);
      expect(result).toBe('null');
    });

    test('应该处理空字符串', () => {
      const result = renderer.render('', context);
      expect(result).toBe('');
    });

    test('应该处理非字符串值', () => {
      expect(renderer.render(123, context)).toBe(123);
      expect(renderer.render(true, context)).toBe(true);
      expect(renderer.render(null, context)).toBe(null);
    });
  });
});
