package com.directive;

import com.directive.directives.BuiltInDirectivesProvider;
import com.directive.orchestration.Orchestrator;
import com.directive.registry.DirectiveProvider;
import com.directive.registry.DirectiveRegistry;
import com.directive.renderer.DefaultValueRenderer;
import com.directive.renderer.ValueRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * DirectiveOrchestrator - 主入口类
 * 提供便捷的 API 创建和配置编排器
 */
public class DirectiveOrchestrator {

    private static final Logger logger = LoggerFactory.getLogger(DirectiveOrchestrator.class);

    private final DirectiveRegistry registry;
    private final ValueRenderer renderer;
    private final Orchestrator orchestrator;

    private DirectiveOrchestrator(Builder builder) {
        this.registry = builder.registry;
        this.renderer = builder.renderer;
        this.orchestrator = new Orchestrator(registry, renderer);

        // 加载内置指令
        if (builder.includeBuiltInDirectives) {
            loadBuiltInDirectives();
        }

        // 加载自定义提供者
        for (DirectiveProvider provider : builder.providers) {
            loadProvider(provider);
        }
    }

    public DirectiveRegistry getRegistry() {
        return registry;
    }

    public ValueRenderer getRenderer() {
        return renderer;
    }

    public Orchestrator getOrchestrator() {
        return orchestrator;
    }

    /**
     * 加载内置指令
     */
    private void loadBuiltInDirectives() {
        logger.info("Loading built-in directives...");
        DirectiveProvider provider = new BuiltInDirectivesProvider();
        loadProvider(provider);
    }

    /**
     * 加载指令提供者
     */
    private void loadProvider(DirectiveProvider provider) {
        logger.info("Loading directive provider: {}", provider.getProviderName());
        registry.registerAll(provider.provideDirectives());
    }

    /**
     * Builder 模式创建 DirectiveOrchestrator
     */
    public static class Builder {
        private DirectiveRegistry registry = new DirectiveRegistry();
        private ValueRenderer renderer = new DefaultValueRenderer();
        private boolean includeBuiltInDirectives = true;
        private List<DirectiveProvider> providers = new ArrayList<>();

        public Builder registry(DirectiveRegistry registry) {
            this.registry = registry;
            return this;
        }

        public Builder renderer(ValueRenderer renderer) {
            this.renderer = renderer;
            return this;
        }

        public Builder includeBuiltInDirectives(boolean include) {
            this.includeBuiltInDirectives = include;
            return this;
        }

        public Builder addProvider(DirectiveProvider provider) {
            this.providers.add(provider);
            return this;
        }

        public DirectiveOrchestrator build() {
            return new DirectiveOrchestrator(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * 创建默认实例
     */
    public static DirectiveOrchestrator createDefault() {
        return builder().build();
    }
}
