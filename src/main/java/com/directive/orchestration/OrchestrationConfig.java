package com.directive.orchestration;

import java.util.List;

/**
 * 编排配置
 */
public class OrchestrationConfig {

    private String name;
    private String description;
    private List<DirectiveInstance> directives;
    private boolean parallel = false;

    public OrchestrationConfig() {
    }

    public OrchestrationConfig(String name, List<DirectiveInstance> directives) {
        this.name = name;
        this.directives = directives;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<DirectiveInstance> getDirectives() {
        return directives;
    }

    public void setDirectives(List<DirectiveInstance> directives) {
        this.directives = directives;
    }

    public boolean isParallel() {
        return parallel;
    }

    public void setParallel(boolean parallel) {
        this.parallel = parallel;
    }

    @Override
    public String toString() {
        return "OrchestrationConfig{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", directives=" + directives +
                ", parallel=" + parallel +
                '}';
    }
}
