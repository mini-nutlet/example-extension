package io.github.mininutlet.ui.panel;

import io.github.mininutlet.core.DetectionEngine;
import io.github.mininutlet.rules.DetectionRule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DetectionRulesPanel extends JPanel {

    private final JComboBox<String> ruleCombo;
    private final DetectionEngine engine;

    public DetectionRulesPanel(DetectionEngine engine) {
        this.engine = engine;
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));

        JLabel label = new JLabel("Detection Rule");
        label.setPreferredSize(new Dimension(95, 24));
        add(label);

        List<String> ruleNames = new ArrayList<>();
        for (DetectionRule rule : engine.getAllRules()) {
            ruleNames.add(rule.name());
        }
        ruleCombo = new JComboBox<>(ruleNames.toArray(new String[0]));
        ruleCombo.setPreferredSize(new Dimension(160, 24));
        ruleCombo.setSelectedIndex(0);
        add(ruleCombo);
    }

    public String getSelectedRule() { return (String) ruleCombo.getSelectedItem(); }
    public void setSelectedRule(String ruleName) { ruleCombo.setSelectedItem(ruleName); }
}
