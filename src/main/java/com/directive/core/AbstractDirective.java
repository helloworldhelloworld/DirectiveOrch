package com.directive.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * 抽象指令基类
 * 提供通用实现，子类只需关注业务逻辑
 */
public abstract class AbstractDirective implements Directive {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    private final String name;
    private final String description;
    private final DirectiveSchema schema;

    protected AbstractDirective(String name, String description, DirectiveSchema schema) {
        this.name = name;
        this.description = description;
        this.schema = schema;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public DirectiveSchema getSchema() {
        return schema;
    }

    @Override
    public ExecutionResult execute(Map<String, Object> params, ExecutionContext context)
            throws DirectiveExecutionException {
        logger.debug("Executing directive: {} with params: {}", name, params);

        try {
            // 验证参数
            validate(params);

            // 执行前钩子
            beforeExecute(params, context);

            // 执行核心逻辑
            Object result = doExecute(params, context);

            // 执行后钩子
            afterExecute(result, params, context);

            return ExecutionResult.success(result);

        } catch (DirectiveValidationException e) {
            logger.error("Validation failed for directive: {}", name, e);
            return ExecutionResult.failure(e);
        } catch (Exception e) {
            logger.error("Execution failed for directive: {}", name, e);
            return ExecutionResult.failure(new DirectiveExecutionException(
                    "Failed to execute directive: " + name, e));
        }
    }

    /**
     * 子类实现具体的执行逻辑
     * @param params 参数
     * @param context 上下文
     * @return 执行结果
     */
    protected abstract Object doExecute(Map<String, Object> params, ExecutionContext context)
            throws Exception;

    /**
     * 执行前钩子，子类可选择性覆盖
     */
    protected void beforeExecute(Map<String, Object> params, ExecutionContext context) {
        // 默认空实现
    }

    /**
     * 执行后钩子，子类可选择性覆盖
     */
    protected void afterExecute(Object result, Map<String, Object> params, ExecutionContext context) {
        // 默认空实现
    }
}
