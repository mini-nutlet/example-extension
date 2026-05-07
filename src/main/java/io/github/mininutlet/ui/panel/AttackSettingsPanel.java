package io.github.mininutlet.ui.panel;

import io.github.mininutlet.common.BurpStyleLabel;
import io.github.mininutlet.common.BurpStyleTextField;
import io.github.mininutlet.model.AttackConfig;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;

public class AttackSettingsPanel extends JPanel {

    private final JSpinner threadSpinner;
    private final BurpStyleTextField delayField;
    private final BurpStyleTextField sleepAfterField;
    private final BurpStyleTextField sleepDurationField;
    private final JSpinner retrySpinner;

    public AttackSettingsPanel() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Attack Settings"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 5, 2, 5);

        threadSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        delayField = new BurpStyleTextField(5);
        delayField.setText("0");
        sleepAfterField = new BurpStyleTextField(5);
        sleepAfterField.setText("0");
        sleepDurationField = new BurpStyleTextField(5);
        sleepDurationField.setText("0");
        retrySpinner = new JSpinner(new SpinnerNumberModel(3, 0, 10, 1));

        addRow(gbc, 0, "Threads:", threadSpinner, "Delay (ms):", delayField);
        addRow(gbc, 1, "Sleep after:", sleepAfterField, "req for (ms):", sleepDurationField);
        addRow(gbc, 2, "Max retries:", retrySpinner, "", new JLabel());
    }

    private void addRow(GridBagConstraints gbc, int row,
                        String l1, JComponent c1, String l2, JComponent c2) {
        gbc.gridy = row;
        gbc.gridx = 0; gbc.weightx = 0;
        add(new BurpStyleLabel(l1, 90), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        add(c1, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        add(new BurpStyleLabel(l2, 80), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25;
        add(c2, gbc);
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
