package com.directive.orchestration;

import com.directive.core.ExecutionContext;

import java.util.Map;

/**
 * 编排执行结果
 */
public class OrchestrationResult {

    private final boolean success;
    private final ExecutionContext context;
    private final Exception error;
    private final long durationMs;

    private OrchestrationResult(boolean success, ExecutionContext context, Exception error, long durationMs) {
        this.success = success;
        this.context = context;
        this.error = error;
        this.durationMs = durationMs;
    }

    public boolean isSuccess() {
        return success;
    }

    public ExecutionContext getContext() {
        return context;
    }

    public Exception getError() {
        return error;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public Map<String, Object> getOutputs() {
        return context != null ? context.getOutputs() : null;
    }

    public Map<String, Object> getVariables() {
        return context != null ? context.getVariables() : null;
    }

    public static OrchestrationResult success(ExecutionContext context, long duration) {
        return new OrchestrationResult(true, context, null, duration);
    }

    public static OrchestrationResult failure(ExecutionContext context, Exception error, long duration) {
        return new OrchestrationResult(false, context, error, duration);
    }

    @Override
    public String toString() {
        return "OrchestrationResult{" +
                "success=" + success +
                ", error=" + error +
                ", durationMs=" + durationMs +
                '}';
    }
}
