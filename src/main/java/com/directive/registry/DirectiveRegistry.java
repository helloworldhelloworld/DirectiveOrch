package com.directive.registry;

import com.directive.core.Directive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 指令注册表
 * 线程安全的注册表实现
 */
public class DirectiveRegistry {

    private static final Logger logger = LoggerFactory.getLogger(DirectiveRegistry.class);

    private final Map<String, Directive> directives = new ConcurrentHashMap<>();

    /**
     * 注册指令
     */
    public void register(Directive directive) {
        if (directive == null) {
            throw new IllegalArgumentException("Directive cannot be null");
        }

        String name = directive.getName();
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Directive name cannot be null or empty");
        }

        if (directives.containsKey(name)) {
            logger.warn("Directive '{}' is already registered, will be overridden", name);
        }

        directives.put(name, directive);
        logger.info("Registered directive: {}", name);
    }

    /**
     * 批量注册指令
     */
    public void registerAll(Collection<Directive> directives) {
        if (directives != null) {
            directives.forEach(this::register);
        }
    }

    /**
     * 注销指令
     */
    public boolean unregister(String name) {
        Directive removed = directives.remove(name);
        if (removed != null) {
            logger.info("Unregistered directive: {}", name);
            return true;
        }
        return false;
    }

    /**
     * 获取指令
     */
    public Optional<Directive> get(String name) {
        return Optional.ofNullable(directives.get(name));
    }

    /**
     * 检查指令是否存在
     */
    public boolean has(String name) {
        return directives.containsKey(name);
    }

    /**
     * 获取所有指令名称
     */
    public Set<String> getAllNames() {
        return new HashSet<>(directives.keySet());
    }

    /**
     * 获取所有指令
     */
    public Collection<Directive> getAllDirectives() {
        return new ArrayList<>(directives.values());
    }

    /**
     * 清空所有指令
     */
    public void clear() {
        directives.clear();
        logger.info("Cleared all directives");
    }

    /**
     * 获取指令数量
     */
    public int size() {
        return directives.size();
    }
}
