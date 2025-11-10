package com.directive.orchestration;

import com.directive.core.*;
import com.directive.registry.DirectiveRegistry;
import com.directive.renderer.ValueRenderer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 编排引擎
 * 支持顺序执行、并行执行、条件执行
 */
public class Orchestrator {

    private static final Logger logger = LoggerFactory.getLogger(Orchestrator.class);

    private final DirectiveRegistry registry;
    private final ValueRenderer renderer;
    private final ObjectMapper objectMapper;

    public Orchestrator(DirectiveRegistry registry, ValueRenderer renderer) {
        this.registry = registry;
        this.renderer = renderer;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 执行编排配置
     */
    public OrchestrationResult execute(OrchestrationConfig config) {
        return execute(config, new HashMap<>());
    }

    /**
     * 执行编排配置（带初始变量）
     */
    public OrchestrationResult execute(OrchestrationConfig config, Map<String, Object> initialVariables) {
        logger.info("Starting orchestration: {}", config.getName());

        ExecutionContext context = new ExecutionContext(initialVariables);
        long startTime = System.currentTimeMillis();

        try {
            if (config.isParallel()) {
                executeParallel(config.getDirectives(), context);
            } else {
                executeSequential(config.getDirectives(), context);
            }

            long duration = System.currentTimeMillis() - startTime;
            logger.info("Orchestration completed successfully in {}ms", duration);

            return OrchestrationResult.success(context, duration);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("Orchestration failed after {}ms", duration, e);

            return OrchestrationResult.failure(context, e, duration);
        }
    }

    /**
     * 从配置文件执行
     */
    public OrchestrationResult executeFromFile(String configPath) throws IOException {
        return executeFromFile(configPath, new HashMap<>());
    }

    /**
     * 从配置文件执行（带初始变量）
     */
    public OrchestrationResult executeFromFile(String configPath, Map<String, Object> initialVariables)
            throws IOException {
        File configFile = new File(configPath);
        OrchestrationConfig config = objectMapper.readValue(configFile, OrchestrationConfig.class);
        return execute(config, initialVariables);
    }

    /**
     * 顺序执行指令
     */
    private void executeSequential(List<DirectiveInstance> instances, ExecutionContext context) {
        for (DirectiveInstance instance : instances) {
            executeDirectiveInstance(instance, context);
        }
    }

    /**
     * 并行执行指令
     */
    private void executeParallel(List<DirectiveInstance> instances, ExecutionContext context) {
        List<CompletableFuture<Void>> futures = instances.stream()
                .map(instance -> CompletableFuture.runAsync(() ->
                        executeDirectiveInstance(instance, context)))
                .collect(Collectors.toList());

        // 等待所有任务完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    /**
     * 执行单个指令实例
     */
    private void executeDirectiveInstance(DirectiveInstance instance, ExecutionContext context) {
        String directiveName = instance.getName();
        String nameSpace = instance.getNameSpace();
        String fullName = instance.getFullName();

        logger.debug("Executing directive instance: {}", fullName);

        try {
            // 1. 检查条件
            if (instance.getCondition() != null && !instance.getCondition().isEmpty()) {
                boolean shouldExecute = renderer.evaluateCondition(instance.getCondition(), context);
                if (!shouldExecute) {
                    logger.info("Skipping directive '{}' due to condition", fullName);
                    return;
                }
            }

            // 2. 获取指令（支持命名空间）
            Directive directive = registry.get(directiveName, nameSpace)
                    .orElseThrow(() -> new DirectiveExecutionException(
                            "Directive not found: " + fullName));

            // 3. 渲染参数（支持 payload 字段）
            Map<String, Object> renderedParams = renderParams(instance.getPayload(), context);

            // 4. 应用默认值
            renderedParams = directive.getSchema().applyDefaults(renderedParams);

            // 5. 执行指令
            ExecutionResult result = directive.execute(renderedParams, context);

            // 6. 保存输出
            if (instance.getOutput() != null && !instance.getOutput().isEmpty()) {
                if (result.isSuccess()) {
                    context.setOutput(instance.getOutput(), result.getData());
                } else {
                    logger.warn("Directive '{}' failed, output not saved", fullName);
                }
            }

            // 7. 检查执行结果
            if (!result.isSuccess()) {
                throw new DirectiveExecutionException(
                        "Directive execution failed: " + fullName,
                        result.getError());
            }

        } catch (DirectiveExecutionException e) {
            throw new RuntimeException("Failed to execute directive: " + fullName, e);
        }
    }

    /**
     * 渲染参数
     */
    private Map<String, Object> renderParams(Map<String, Object> params, ExecutionContext context) {
        if (params == null || params.isEmpty()) {
            return new HashMap<>();
        }

        Map<String, Object> rendered = new HashMap<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            Object renderedValue = renderer.render(entry.getValue(), context);
            rendered.put(entry.getKey(), renderedValue);
        }

        return rendered;
    }
}
