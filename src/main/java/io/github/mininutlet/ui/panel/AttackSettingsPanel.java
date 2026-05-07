package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.AttackConfig;

import javax.swing.*;
import java.awt.*;

public class AttackSettingsPanel extends JPanel {

    private final JSpinner threadSpinner;
    private final JTextField delayField;
    private final JTextField sleepAfterField;
    private final JTextField sleepDurationField;
    private final JSpinner retrySpinner;

    public AttackSettingsPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        threadSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        delayField = new JTextField("0", 5);
        sleepAfterField = new JTextField("0", 5);
        sleepDurationField = new JTextField("0", 5);
        retrySpinner = new JSpinner(new SpinnerNumberModel(3, 0, 10, 1));

        threadSpinner.setPreferredSize(new Dimension(80, 24));
        delayField.setPreferredSize(new Dimension(80, 24));
        sleepAfterField.setPreferredSize(new Dimension(80, 24));
        sleepDurationField.setPreferredSize(new Dimension(80, 24));
        retrySpinner.setPreferredSize(new Dimension(80, 24));

        addRow(gbc, 0, "Threads", threadSpinner);
        addRow(gbc, 1, "Delay (ms)", delayField);
        addRow(gbc, 2, "Sleep After N Req", sleepAfterField);
        addRow(gbc, 3, "Sleep Duration (ms)", sleepDurationField);
        addRow(gbc, 4, "Max Retries", retrySpinner);
    }

    private void addRow(GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridy = row;
        gbc.gridx = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.WEST;
        add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.EAST;
        add(comp, gbc);
    }

    public void applyTo(AttackConfig config) {
        config.setThreadCount((Integer) threadSpinner.getValue());
        try { config.setRequestDelayMs(Integer.parseInt(delayField.getText().trim())); } catch (NumberFormatException e) {}
        try { config.setSleepAfterNRequests(Integer.parseInt(sleepAfterField.getText().trim())); } catch (NumberFormatException e) {}
        try { config.setSleepDurationMs(Integer.parseInt(sleepDurationField.getText().trim())); } catch (NumberFormatException e) {}
        config.setMaxRetries((Integer) retrySpinner.getValue());
    }

    public void loadFrom(AttackConfig config) {
        threadSpinner.setValue(config.getThreadCount());
        delayField.setText(String.valueOf(config.getRequestDelayMs()));
        sleepAfterField.setText(String.valueOf(config.getSleepAfterNRequests()));
        sleepDurationField.setText(String.valueOf(config.getSleepDurationMs()));
        retrySpinner.setValue(config.getMaxRetries());
    }
}
