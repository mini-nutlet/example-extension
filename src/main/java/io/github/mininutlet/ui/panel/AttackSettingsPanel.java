package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.AttackConfig;

import javax.swing.*;
import java.awt.*;

public class AttackSettingsPanel extends JPanel {

    private final JSpinner threadSpinner;
    private final JSpinner delaySpinner;
    private final JSpinner sleepAfterSpinner;
    private final JSpinner sleepDurationSpinner;
    private final JSpinner retrySpinner;

    public AttackSettingsPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        threadSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        delaySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 100));
        sleepAfterSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        sleepDurationSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 60000, 500));
        retrySpinner = new JSpinner(new SpinnerNumberModel(3, 0, 10, 1));

        Dimension fieldSize = new Dimension(90, 24);
        threadSpinner.setPreferredSize(fieldSize);
        delaySpinner.setPreferredSize(fieldSize);
        sleepAfterSpinner.setPreferredSize(fieldSize);
        sleepDurationSpinner.setPreferredSize(fieldSize);
        retrySpinner.setPreferredSize(fieldSize);

        addRow(gbc, 0, "Threads", threadSpinner);
        addRow(gbc, 1, "Delay (ms)", delaySpinner);
        addRow(gbc, 2, "Sleep After N Req", sleepAfterSpinner);
        addRow(gbc, 3, "Sleep Duration (ms)", sleepDurationSpinner);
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
        config.setRequestDelayMs((Integer) delaySpinner.getValue());
        config.setSleepAfterNRequests((Integer) sleepAfterSpinner.getValue());
        config.setSleepDurationMs((Integer) sleepDurationSpinner.getValue());
        config.setMaxRetries((Integer) retrySpinner.getValue());
    }

    public void loadFrom(AttackConfig config) {
        threadSpinner.setValue(config.getThreadCount());
        delaySpinner.setValue(config.getRequestDelayMs());
        sleepAfterSpinner.setValue(config.getSleepAfterNRequests());
        sleepDurationSpinner.setValue(config.getSleepDurationMs());
        retrySpinner.setValue(config.getMaxRetries());
    }
}
