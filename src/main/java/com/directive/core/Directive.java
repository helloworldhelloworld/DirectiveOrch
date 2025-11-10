package com.directive.core;

import java.util.Map;

/**
 * 指令接口 - 所有指令的基础接口
 * 支持策略模式，每个指令都是一个独立的策略
 */
public interface Directive {

    /**
     * 获取指令名称
     * @return 指令唯一标识名称
     */
    String getName();

    /**
     * 获取指令描述
     * @return 指令功能描述
     */
    String getDescription();

    /**
     * 获取参数 Schema
     * @return 参数定义的 Schema
     */
    DirectiveSchema getSchema();

    /**
     * 执行指令
     * @param params 参数
     * @param context 执行上下文
     * @return 执行结果
     * @throws DirectiveExecutionException 执行异常
     */
    ExecutionResult execute(Map<String, Object> params, ExecutionContext context)
            throws DirectiveExecutionException;

    /**
     * 验证参数
     * @param params 参数
     * @throws DirectiveValidationException 验证失败异常
     */
    default void validate(Map<String, Object> params) throws DirectiveValidationException {
        getSchema().validate(params);
    }
}
