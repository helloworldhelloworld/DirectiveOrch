package com.directive.registry;

import com.directive.core.Directive;

import java.util.Collection;

/**
 * 指令提供者接口
 * 支持 SPI (Service Provider Interface) 机制
 */
public interface DirectiveProvider {

    /**
     * 提供指令集合
     * @return 指令集合
     */
    Collection<Directive> provideDirectives();

    /**
     * 获取提供者名称
     * @return 提供者名称
     */
    default String getProviderName() {
        return getClass().getSimpleName();
    }

    /**
     * 获取优先级（数字越小优先级越高）
     * @return 优先级
     */
    default int getPriority() {
        return 100;
    }
}
