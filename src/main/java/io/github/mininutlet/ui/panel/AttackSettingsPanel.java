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
        gbc.insets = new Insets(2, 5, 2, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        threadSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        threadSpinner.setFont(new Font("Dialog", Font.PLAIN, 12));
        delayField = createField("0");
        sleepAfterField = createField("0");
        sleepDurationField = createField("0");
        retrySpinner = new JSpinner(new SpinnerNumberModel(3, 0, 10, 1));
        retrySpinner.setFont(new Font("Dialog", Font.PLAIN, 12));

        Dimension fieldSize = new Dimension(80, 24);
        delayField.setPreferredSize(fieldSize);
        sleepAfterField.setPreferredSize(fieldSize);
        sleepDurationField.setPreferredSize(fieldSize);
        threadSpinner.setPreferredSize(fieldSize);
        retrySpinner.setPreferredSize(fieldSize);

        addRow(gbc, 0, "Threads", threadSpinner, "Delay (ms)", delayField);
        addRow(gbc, 1, "Sleep After", sleepAfterField, "Req For (ms)", sleepDurationField);
        addRow(gbc, 2, "Max Retries", retrySpinner, null, null);
    }

    private JTextField createField(String text) {
        JTextField f = new JTextField(text, 6);
        f.setFont(new Font("Dialog", Font.PLAIN, 12));
        return f;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Dialog", Font.PLAIN, 12));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    private void addRow(GridBagConstraints gbc, int row,
                        String l1, JComponent c1, String l2, JComponent c2) {
        gbc.gridy = row;
        gbc.gridx = 0; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(createLabel(l1 + (l2 != null ? "" : "  ")), gbc);
        gbc.gridx = 1; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(c1, gbc);
        if (l2 != null && c2 != null) {
            gbc.gridx = 2; gbc.weightx = 0;
            gbc.insets = new Insets(2, 15, 2, 5);
            add(createLabel(l2), gbc);
            gbc.gridx = 3; gbc.weightx = 1.0;
            gbc.anchor = GridBagConstraints.WEST;
            add(c2, gbc);
            gbc.insets = new Insets(2, 5, 2, 5);
        }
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
