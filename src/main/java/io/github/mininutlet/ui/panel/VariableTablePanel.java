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
    private final JPanel editPanel;
    private final GridBagConstraints gbc;

    public VariableTablePanel() {
        setLayout(new BorderLayout(0, 0));

        model = new VariableTableModel();
        table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(280, 150));
        add(scrollPane, BorderLayout.CENTER);

        editPanel = new JPanel(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        editPanel.add(new JLabel("Path"), gbc);

        valueField = new JTextField(15);
        valueField.setPreferredSize(new Dimension(150, 24));
        gbc.gridx = 1; gbc.weightx = 1.0;
        editPanel.add(valueField, gbc);

        JButton openBtn = new JButton("Open");
        openBtn.setPreferredSize(new Dimension(60, 24));
        openBtn.addActionListener(e -> browseFile());
        gbc.gridx = 2; gbc.weightx = 0;
        editPanel.add(openBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        editPanel.add(new JLabel("Type"), gbc);

        payloadCombo = new JComboBox<>(new VariableType[]{VariableType.FIXED, VariableType.WORDLIST, VariableType.VARIABLE_POOL});
        payloadCombo.setPreferredSize(new Dimension(150, 24));
        payloadCombo.addActionListener(e -> {});
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        editPanel.add(payloadCombo, gbc);

        gbc.gridwidth = 1;

        add(editPanel, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(55, 80));
        JButton editBtn = new JButton("Edit");
        editBtn.setPreferredSize(new Dimension(50, 24));
        editBtn.setMaximumSize(new Dimension(50, 24));
        editBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        editBtn.addActionListener(e -> applyFill());
        leftPanel.add(editBtn);
        add(leftPanel, BorderLayout.WEST);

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
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.gridwidth = 1;
        editPanel.add(new JLabel("Detection Rule"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        editPanel.add(detectionRulePanel.getComponent(0), gbc);
        editPanel.revalidate();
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
