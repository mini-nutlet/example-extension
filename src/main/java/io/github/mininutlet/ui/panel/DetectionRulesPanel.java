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
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel label = new JLabel("Detection Rule");
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(label);

        List<String> ruleNames = new ArrayList<>();
        for (DetectionRule rule : engine.getAllRules()) {
            ruleNames.add(rule.name());
        }
        ruleCombo = new JComboBox<>(ruleNames.toArray(new String[0]));
        ruleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        ruleCombo.setSelectedIndex(0);
        JPanel comboWrapper = new JPanel(new BorderLayout());
        comboWrapper.add(ruleCombo, BorderLayout.CENTER);
        comboWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(comboWrapper);
    }

    public String getSelectedRule() { return (String) ruleCombo.getSelectedItem(); }
    public void setSelectedRule(String ruleName) { ruleCombo.setSelectedItem(ruleName); }
}
