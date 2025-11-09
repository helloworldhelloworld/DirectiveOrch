package com.directive.renderer;

import com.directive.core.ExecutionContext;

/**
 * 值渲染器接口
 * 支持策略模式，可以有多种渲染实现
 */
public interface ValueRenderer {

    /**
     * 渲染值
     * @param value 原始值
     * @param context 执行上下文
     * @return 渲染后的值
     */
    Object render(Object value, ExecutionContext context);

    /**
     * 渲染字符串
     * @param template 模板字符串
     * @param context 执行上下文
     * @return 渲染后的字符串
     */
    String renderString(String template, ExecutionContext context);

    /**
     * 评估条件表达式
     * @param condition 条件表达式
     * @param context 执行上下文
     * @return 条件结果
     */
    boolean evaluateCondition(String condition, ExecutionContext context);
}
