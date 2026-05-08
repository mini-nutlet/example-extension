package io.github.mininutlet.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Flow {
    private final String id;
    private String name;
    private List<Stage> stages = new ArrayList<>();
    private AttackConfig attackConfig = new AttackConfig();
    private List<String> enabledDetectionRules = new ArrayList<>();

    public Flow(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Stage> getStages() { return stages; }
    public AttackConfig getAttackConfig() { return attackConfig; }
    public void setAttackConfig(AttackConfig attackConfig) { this.attackConfig = attackConfig; }
    public List<String> getEnabledDetectionRules() { return enabledDetectionRules; }

    public Stage addStage(String name) {
        Stage stage = new Stage(name, stages.size() + 1);
        stages.add(stage);
        return stage;
    }

    public void removeStage(Stage stage) {
        stages.remove(stage);
        reorderStages();
    }

    private void reorderStages() {
        for (int i = 0; i < stages.size(); i++) {
            stages.get(i).setOrder(i + 1);
        }
    }
}
