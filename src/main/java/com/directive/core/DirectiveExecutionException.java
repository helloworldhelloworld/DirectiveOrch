package com.directive.core;

/**
 * 指令执行异常
 */
public class DirectiveExecutionException extends DirectiveException {

    public DirectiveExecutionException(String message) {
        super(message);
    }

    public DirectiveExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
