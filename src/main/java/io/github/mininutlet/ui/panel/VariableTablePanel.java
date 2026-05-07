package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.Variable;
import io.github.mininutlet.model.VariableType;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class VariableTablePanel extends JPanel {

    private final JTable table;
    private final VariableTableModel model;
    private final JComboBox<VariableType> payloadCombo;
    private final JTextField valueField;

    private static final Dimension BTN_SIZE = new Dimension(110, 26);

    public VariableTablePanel() {
        setLayout(new BorderLayout(5, 0));

        model = new VariableTableModel();
        table = new JTable(model);
        table.setRowHeight(24);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(280, 100));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel leftBtnPanel = new JPanel();
        leftBtnPanel.setLayout(new BoxLayout(leftBtnPanel, BoxLayout.Y_AXIS));
        leftBtnPanel.setPreferredSize(new Dimension(120, 80));

        JButton fillBtn = new JButton("Edit");
        fillBtn.setPreferredSize(BTN_SIZE); fillBtn.setMinimumSize(BTN_SIZE); fillBtn.setMaximumSize(BTN_SIZE);
        fillBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        fillBtn.addActionListener(e -> applyFill());
        leftBtnPanel.add(fillBtn);
        leftBtnPanel.add(Box.createVerticalStrut(3));

        JButton browseBtn = new JButton("Browse");
        browseBtn.setPreferredSize(BTN_SIZE); browseBtn.setMinimumSize(BTN_SIZE); browseBtn.setMaximumSize(BTN_SIZE);
        browseBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        browseBtn.addActionListener(e -> browseFile());
        leftBtnPanel.add(browseBtn);

        add(leftBtnPanel, BorderLayout.WEST);

        JPanel editPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel pathLabel = new JLabel("Path");
        pathLabel.setHorizontalAlignment(SwingConstants.LEFT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weightx = 1.0;
        editPanel.add(pathLabel, gbc);
        gbc.gridwidth = 1;

        payloadCombo = new JComboBox<>(new VariableType[]{VariableType.FIXED, VariableType.WORDLIST, VariableType.VARIABLE_POOL});
        payloadCombo.setPreferredSize(new Dimension(130, 24));
        payloadCombo.addActionListener(e -> {});
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        editPanel.add(payloadCombo, gbc);

        valueField = new JTextField(15);
        valueField.setPreferredSize(new Dimension(180, 24));
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        editPanel.add(valueField, gbc);

        add(editPanel, BorderLayout.NORTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Variable v = model.getVariableAt(row);
                payloadCombo.setSelectedItem(v.getType());
                switch (v.getType()) {
                    case FIXED: valueField.setText(v.getFixedValue()); break;
                    case WORDLIST: valueField.setText(v.getPayloadPath()); break;
                    case VARIABLE_POOL: valueField.setText(v.getPoolRef()); break;
                }
            }
        });
    }

    public void setDetectionRulePanel(JComponent detectionRulePanel) {
        JPanel centerPanel = (JPanel) ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (centerPanel != null) {
            centerPanel.add(detectionRulePanel, BorderLayout.NORTH);
            centerPanel.revalidate();
        }
    }

    private void browseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (f.isDirectory() || f.getName().endsWith(".pld")) {
                valueField.setText(f.getAbsolutePath());
            }
        }
    }

    private void applyFill() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Variable v = model.getVariableAt(row);
        VariableType type = (VariableType) payloadCombo.getSelectedItem();
        v.setType(type);
        String val = valueField.getText().trim();
        switch (type) {
            case FIXED: v.setFixedValue(val); break;
            case WORDLIST: v.setPayloadPath(val); break;
            case VARIABLE_POOL: v.setPoolRef(val); break;
        }
        v.setFilled(!val.isEmpty());
        model.fireTableRowsUpdated(row, row);
    }

    public void setVariables(List<Variable> variables) { model.setVariables(variables); }
    public List<Variable> getVariables() { return model.getVariables(); }

    private static class VariableTableModel extends AbstractTableModel {
        private final String[] columns = {"Variable", "Payload", "Source/Value", "Filled"};
        private List<Variable> variables = new ArrayList<>();
        void setVariables(List<Variable> vars) { this.variables = vars; fireTableDataChanged(); }
        List<Variable> getVariables() { return variables; }
        Variable getVariableAt(int row) { return variables.get(row); }
        @Override public int getRowCount() { return variables.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override
        public Object getValueAt(int row, int col) {
            Variable v = variables.get(row);
            switch (col) {
                case 0: return "<<" + v.getName() + ">>";
                case 1: return v.getType().name();
                case 2: switch (v.getType()) {
                    case FIXED: return v.getFixedValue();
                    case WORDLIST: return v.getPayloadPath();
                    case VARIABLE_POOL: return v.getPoolRef();
                    default: return "";
                }
                case 3: return v.isFilled() ? "\u2714" : "\u2718";
                default: return "";
            }
        }
    }
}
