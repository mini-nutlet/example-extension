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
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 2));

        JLabel label = new JLabel("Rule");
        label.setFont(new Font("Dialog", Font.PLAIN, 12));
        label.setPreferredSize(new Dimension(35, 24));
        add(label);

        List<String> ruleNames = new ArrayList<>();
        for (DetectionRule rule : engine.getAllRules()) {
            ruleNames.add(rule.name());
        }
        ruleCombo = new JComboBox<>(ruleNames.toArray(new String[0]));
        ruleCombo.setFont(new Font("Dialog", Font.PLAIN, 12));
        ruleCombo.setPreferredSize(new Dimension(180, 24));
        ruleCombo.setSelectedIndex(0);
        add(ruleCombo);
    }

    public String getSelectedRule() {
        return (String) ruleCombo.getSelectedItem();
    }

    public void setSelectedRule(String ruleName) {
        ruleCombo.setSelectedItem(ruleName);
    }
}
