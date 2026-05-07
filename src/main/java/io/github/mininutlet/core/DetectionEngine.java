package io.github.mininutlet.core;

import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;
import io.github.mininutlet.rules.DetectionRule;

import java.util.ArrayList;
import java.util.List;

public class DetectionEngine {
    private final List<DetectionRule> allRules = new ArrayList<>();
    private List<String> enabledRuleNames = new ArrayList<>();

    public DetectionEngine() {
        registerBuiltinRules();
    }

    private void registerBuiltinRules() {
        allRules.add(new io.github.mininutlet.rules.SqlInjectionRule());
        allRules.add(new io.github.mininutlet.rules.XssInjectionRule());
        allRules.add(new io.github.mininutlet.rules.LogInjectionRule());
    }

    public List<DetectionRule> getAllRules() {
        return new ArrayList<>(allRules);
    }

    public void setEnabledRules(List<String> ruleNames) {
        this.enabledRuleNames = ruleNames;
    }

    public DetectionResult evaluate(AttackResult result) {
        DetectionResult worst = DetectionResult.SAFE;
        for (DetectionRule rule : allRules) {
            if (!enabledRuleNames.contains(rule.name())) continue;
            DetectionResult r = rule.evaluate(result);
            if (r.ordinal() < worst.ordinal()) {
                worst = r;
            }
        }
        return worst;
    }
}
