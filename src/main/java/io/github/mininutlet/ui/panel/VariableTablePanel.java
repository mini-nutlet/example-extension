package io.github.mininutlet.ui.panel;

import io.github.mininutlet.common.*;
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
    private final JButton fillBtn;
    private final JTextField valueField;
    private final BurpStyleComboBox<VariableType> typeCombo;

    public VariableTablePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Variables"));

        model = new VariableTableModel();
        table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(300, 100));
        add(scrollPane, BorderLayout.CENTER);

        JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        typeCombo = new BurpStyleComboBox<>();
        typeCombo.addItem(VariableType.FIXED);
        typeCombo.addItem(VariableType.WORDLIST);
        typeCombo.addItem(VariableType.VARIABLE_POOL);
        typeCombo.addActionListener(e -> updateValueField());

        valueField = new BurpStyleTextField(12);

        JButton browseBtn = new BurpStyleButton("...");
        browseBtn.setPreferredSize(new Dimension(28, 24));
        browseBtn.addActionListener(e -> browseFile());

        fillBtn = new BurpStyleButton("Fill");
        fillBtn.addActionListener(e -> applyFill());

        editPanel.add(new BurpStyleLabel("Type:"));
        editPanel.add(typeCombo);
        editPanel.add(valueField);
        editPanel.add(browseBtn);
        editPanel.add(fillBtn);
        add(editPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Variable v = model.getVariableAt(row);
                typeCombo.setSelectedItem(v.getType());
                updateValueField();
                switch (v.getType()) {
                    case FIXED:
                        valueField.setText(v.getFixedValue());
                        break;
                    case WORDLIST:
                        valueField.setText(v.getPayloadPath());
                        break;
                    case VARIABLE_POOL:
                        valueField.setText(v.getPoolRef());
                        break;
                }
            }
        });
    }

    private void updateValueField() {
        VariableType t = (VariableType) typeCombo.getSelectedItem();
        boolean showBrowse = t == VariableType.WORDLIST;
        valueField.getParent().getComponent(2).setVisible(showBrowse);
    }

    private void browseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (f.isDirectory() || f.getName().endsWith(".pld")) {
                valueField.setText(f.getAbsolutePath());
            } else {
                JOptionPane.showMessageDialog(this, "Please select a .pld file or a directory", "Invalid Selection", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void applyFill() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Variable v = model.getVariableAt(row);
        VariableType type = (VariableType) typeCombo.getSelectedItem();
        v.setType(type);
        String val = valueField.getText().trim();
        switch (type) {
            case FIXED:
                v.setFixedValue(val);
                break;
            case WORDLIST:
                v.setPayloadPath(val);
                break;
            case VARIABLE_POOL:
                v.setPoolRef(val);
                break;
        }
        v.setFilled(!val.isEmpty());
        model.fireTableRowsUpdated(row, row);
    }

    public void setVariables(List<Variable> variables) {
        model.setVariables(variables);
    }

    public List<Variable> getVariables() {
        return model.getVariables();
    }

    private static class VariableTableModel extends AbstractTableModel {
        private final String[] columns = {"Variable", "Type", "Source/Value", "Filled"};
        private List<Variable> variables = new ArrayList<>();

        void setVariables(List<Variable> vars) {
            this.variables = vars;
            fireTableDataChanged();
        }

        List<Variable> getVariables() {
            return variables;
        }

        Variable getVariableAt(int row) {
            return variables.get(row);
        }

        @Override
        public int getRowCount() { return variables.size(); }

        @Override
        public int getColumnCount() { return columns.length; }

        @Override
        public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Variable v = variables.get(row);
            switch (col) {
                case 0: return "<<" + v.getName() + ">>";
                case 1: return v.getType().name();
                case 2:
                    switch (v.getType()) {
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
