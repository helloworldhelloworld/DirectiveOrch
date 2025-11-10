package com.directive.core;

/**
 * 指令验证异常
 */
public class DirectiveValidationException extends DirectiveException {

    public DirectiveValidationException(String message) {
        super(message);
    }

    public DirectiveValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
