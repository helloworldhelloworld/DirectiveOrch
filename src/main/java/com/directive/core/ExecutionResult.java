package com.directive.core;

/**
 * 执行结果
 */
public class ExecutionResult {

    private final boolean success;
    private final Object data;
    private final Exception error;

    private ExecutionResult(boolean success, Object data, Exception error) {
        this.success = success;
        this.data = data;
        this.error = error;
    }

    public boolean isSuccess() {
        return success;
    }

    public Object getData() {
        return data;
    }

    public Exception getError() {
        return error;
    }

    public static ExecutionResult success(Object data) {
        return new ExecutionResult(true, data, null);
    }

    public static ExecutionResult failure(Exception error) {
        return new ExecutionResult(false, null, error);
    }

    @Override
    public String toString() {
        return "ExecutionResult{" +
                "success=" + success +
                ", data=" + data +
                ", error=" + error +
                '}';
    }
}
