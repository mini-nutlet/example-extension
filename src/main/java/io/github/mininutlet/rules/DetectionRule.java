package io.github.mininutlet.rules;

import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;

public interface DetectionRule {
    String name();
    String description();
    boolean isEnabledByDefault();
    DetectionResult evaluate(AttackResult result);
}
