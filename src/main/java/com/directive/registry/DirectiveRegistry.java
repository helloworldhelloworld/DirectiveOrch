package com.directive.registry;

import com.directive.core.Directive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 指令注册表
 * 支持命名空间的线程安全注册表实现
 */
public class DirectiveRegistry {

    private static final Logger logger = LoggerFactory.getLogger(DirectiveRegistry.class);

    // 全局指令存储：key = name, value = directive
    private final Map<String, Directive> directives = new ConcurrentHashMap<>();

    // 命名空间指令存储：key = nameSpace:name, value = directive
    private final Map<String, Directive> namespacedDirectives = new ConcurrentHashMap<>();

    /**
     * 注册指令（无命名空间）
     */
    public void register(Directive directive) {
        register(directive, null);
    }

    /**
     * 注册指令（带命名空间）
     */
    public void register(Directive directive, String nameSpace) {
        if (directive == null) {
            throw new IllegalArgumentException("Directive cannot be null");
        }

        String name = directive.getName();
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Directive name cannot be null or empty");
        }

        String fullName = buildFullName(name, nameSpace);

        if (nameSpace != null && !nameSpace.isEmpty()) {
            // 注册到命名空间
            if (namespacedDirectives.containsKey(fullName)) {
                logger.warn("Directive '{}' is already registered, will be overridden", fullName);
            }
            namespacedDirectives.put(fullName, directive);
            logger.info("Registered namespaced directive: {}", fullName);
        } else {
            // 注册到全局
            if (directives.containsKey(name)) {
                logger.warn("Directive '{}' is already registered, will be overridden", name);
            }
            directives.put(name, directive);
            logger.info("Registered directive: {}", name);
        }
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
     * 批量注册指令（带命名空间）
     */
    public void registerAll(Collection<Directive> directives, String nameSpace) {
        if (directives != null) {
            directives.forEach(d -> register(d, nameSpace));
        }
    }

    /**
     * 注销指令
     */
    public boolean unregister(String name) {
        return unregister(name, null);
    }

    /**
     * 注销指令（支持命名空间）
     */
    public boolean unregister(String name, String nameSpace) {
        String fullName = buildFullName(name, nameSpace);
        Directive removed;

        if (nameSpace != null && !nameSpace.isEmpty()) {
            removed = namespacedDirectives.remove(fullName);
        } else {
            removed = directives.remove(name);
        }

        if (removed != null) {
            logger.info("Unregistered directive: {}", fullName);
            return true;
        }
        return false;
    }

    /**
     * 获取指令（支持命名空间）
     */
    public Optional<Directive> get(String name, String nameSpace) {
        // 优先从命名空间查找
        if (nameSpace != null && !nameSpace.isEmpty()) {
            String fullName = buildFullName(name, nameSpace);
            Directive directive = namespacedDirectives.get(fullName);
            if (directive != null) {
                return Optional.of(directive);
            }
        }

        // 从全局查找
        return Optional.ofNullable(directives.get(name));
    }

    /**
     * 获取指令（无命名空间）
     */
    public Optional<Directive> get(String name) {
        return get(name, null);
    }

    /**
     * 检查指令是否存在
     */
    public boolean has(String name) {
        return has(name, null);
    }

    /**
     * 检查指令是否存在（支持命名空间）
     */
    public boolean has(String name, String nameSpace) {
        if (nameSpace != null && !nameSpace.isEmpty()) {
            String fullName = buildFullName(name, nameSpace);
            if (namespacedDirectives.containsKey(fullName)) {
                return true;
            }
        }
        return directives.containsKey(name);
    }

    /**
     * 获取所有指令名称
     */
    public Set<String> getAllNames() {
        Set<String> names = new HashSet<>(directives.keySet());
        names.addAll(namespacedDirectives.keySet());
        return names;
    }

    /**
     * 获取所有指令
     */
    public Collection<Directive> getAllDirectives() {
        List<Directive> all = new ArrayList<>(directives.values());
        all.addAll(namespacedDirectives.values());
        return all;
    }

    /**
     * 获取指定命名空间下的所有指令
     */
    public Map<String, Directive> getDirectivesByNamespace(String nameSpace) {
        Map<String, Directive> result = new HashMap<>();
        String prefix = nameSpace + ":";

        for (Map.Entry<String, Directive> entry : namespacedDirectives.entrySet()) {
            if (entry.getKey().startsWith(prefix)) {
                result.put(entry.getKey(), entry.getValue());
            }
        }

        return result;
    }

    /**
     * 清空所有指令
     */
    public void clear() {
        directives.clear();
        namespacedDirectives.clear();
        logger.info("Cleared all directives");
    }

    /**
     * 获取指令数量
     */
    public int size() {
        return directives.size() + namespacedDirectives.size();
    }

    /**
     * 构建完整名称
     */
    private String buildFullName(String name, String nameSpace) {
        if (nameSpace != null && !nameSpace.isEmpty()) {
            return nameSpace + ":" + name;
        }
        return name;
    }
}
