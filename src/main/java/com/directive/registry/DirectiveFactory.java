package com.directive.registry;

import com.directive.core.Directive;

/**
 * 指令工厂接口
 * 支持工厂模式创建指令实例
 */
public interface DirectiveFactory {

    /**
     * 创建指令实例
     * @return 指令实例
     */
    Directive createDirective();

    /**
     * 获取指令名称
     * @return 指令名称
     */
    String getDirectiveName();
}
