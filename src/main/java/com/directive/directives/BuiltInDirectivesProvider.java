package com.directive.directives;

import com.directive.core.Directive;
import com.directive.registry.DirectiveProvider;

import java.util.Arrays;
import java.util.Collection;

/**
 * 内置指令提供者
 */
public class BuiltInDirectivesProvider implements DirectiveProvider {

    @Override
    public Collection<Directive> provideDirectives() {
        return Arrays.asList(
                new LogDirective(),
                new SetDirective(),
                new MathDirective()
        );
    }

    @Override
    public String getProviderName() {
        return "BuiltInDirectivesProvider";
    }

    @Override
    public int getPriority() {
        return 0; // 最高优先级
    }
}
