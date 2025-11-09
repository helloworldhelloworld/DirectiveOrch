package com.directive.core;

/**
 * 指令异常基类
 */
public class DirectiveException extends Exception {

    public DirectiveException(String message) {
        super(message);
    }

    public DirectiveException(String message, Throwable cause) {
        super(message, cause);
    }
}
