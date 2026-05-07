package io.github.mininutlet.ui.panel;

import io.github.mininutlet.core.DetectionEngine;
import io.github.mininutlet.rules.DetectionRule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DetectionRulesPanel extends JPanel {

    private final List<JCheckBox> checkBoxes = new ArrayList<>();
    private final DetectionEngine engine;

    public DetectionRulesPanel(DetectionEngine engine) {
        this.engine = engine;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("Detection Rules"));

        for (DetectionRule rule : engine.getAllRules()) {
            JCheckBox cb = new JCheckBox(rule.name(), rule.isEnabledByDefault());
            cb.setToolTipText(rule.description());
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkBoxes.add(cb);
            add(cb);
        }
    }

    public List<String> getEnabledRules() {
        List<String> enabled = new ArrayList<>();
        for (int i = 0; i < checkBoxes.size(); i++) {
            if (checkBoxes.get(i).isSelected()) {
                enabled.add(engine.getAllRules().get(i).name());
            }
        }
        return enabled;
    }

    public void setEnabledRules(List<String> ruleNames) {
        for (int i = 0; i < checkBoxes.size(); i++) {
            checkBoxes.get(i).setSelected(ruleNames.contains(engine.getAllRules().get(i).name()));
        }
    }
}
