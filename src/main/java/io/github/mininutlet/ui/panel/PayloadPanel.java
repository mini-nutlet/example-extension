package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.Variable;
import io.github.mininutlet.model.VariableType;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PayloadPanel extends JPanel {

    private final JTable table;
    private final VariableTableModel model;
    private final JComboBox<VariableType> pathTypeCombo;
    private final JTextField pathValueField;
    private final DetectionRulesPanel detectionRulesPanel;

    public PayloadPanel(DetectionRulesPanel detectionRulesPanel) {
        this.detectionRulesPanel = detectionRulesPanel;
        setLayout(new BorderLayout(0, 0));

        // --- Payload config (NORTH) ---
        JPanel configPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        Dimension labelSize = new Dimension(100, 24);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel l = new JLabel("Path"); l.setPreferredSize(labelSize);
        configPanel.add(l, gbc);
        pathValueField = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1.0;
        configPanel.add(pathValueField, gbc);
        JButton openBtn = new JButton("Open");
        openBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if (f.isDirectory() || f.getName().endsWith(".pld")) {
                    pathValueField.setText(f.getAbsolutePath());
                    applyPathToSelectedVariable();
                }
            }
        });
        gbc.gridx = 2; gbc.weightx = 0;
        configPanel.add(openBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        l = new JLabel("Type"); l.setPreferredSize(labelSize);
        configPanel.add(l, gbc);
        pathTypeCombo = new JComboBox<>(new VariableType[]{VariableType.FIXED, VariableType.WORDLIST, VariableType.VARIABLE_POOL});
        pathTypeCombo.addActionListener(e -> applyPathToSelectedVariable());
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        configPanel.add(pathTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.gridwidth = 1;
        l = new JLabel("Detection Rule"); l.setPreferredSize(labelSize);
        configPanel.add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        configPanel.add(detectionRulesPanel, gbc);

        add(configPanel, BorderLayout.NORTH);

        // --- Variables table (CENTER) ---
        model = new VariableTableModel();
        table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(280, 200));
        add(scrollPane, BorderLayout.CENTER);

        // --- Edit button (WEST) ---
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(55, 80));

        JButton editBtn = new JButton("Edit");
        editBtn.setPreferredSize(new Dimension(50, 24));
        editBtn.setMaximumSize(new Dimension(50, 24));
        editBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        editBtn.addActionListener(e -> applyEdit());
        leftPanel.add(editBtn);
        add(leftPanel, BorderLayout.WEST);

        // --- Variable selection → update Path/Type fields ---
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    Variable v = model.getVariableAt(row);
                    pathTypeCombo.setSelectedItem(v.getType());
                    switch (v.getType()) {
                        case FIXED: pathValueField.setText(v.getFixedValue()); break;
                        case WORDLIST: pathValueField.setText(v.getPayloadPath()); break;
                        case VARIABLE_POOL: pathValueField.setText(v.getPoolRef()); break;
                    }
                }
            }
        });
    }

    private void applyPathToSelectedVariable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Variable v = model.getVariableAt(row);
        v.setType((VariableType) pathTypeCombo.getSelectedItem());
        String val = pathValueField.getText().trim();
        switch (v.getType()) {
            case FIXED: v.setFixedValue(val); break;
            case WORDLIST: v.setPayloadPath(val); break;
            case VARIABLE_POOL: v.setPoolRef(val); break;
        }
        v.setFilled(!val.isEmpty());
        model.fireTableRowsUpdated(row, row);
    }

    private void applyEdit() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Variable v = model.getVariableAt(row);
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Variable", true);
        dlg.setSize(400, 200);
        dlg.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Type"), gbc);
        JComboBox<VariableType> typeCombo = new JComboBox<>(new VariableType[]{VariableType.FIXED, VariableType.WORDLIST, VariableType.VARIABLE_POOL});
        typeCombo.setSelectedItem(v.getType());
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Value"), gbc);
        JTextField valField = new JTextField(20);
        switch (v.getType()) {
            case FIXED: valField.setText(v.getFixedValue()); break;
            case WORDLIST: valField.setText(v.getPayloadPath()); break;
            case VARIABLE_POOL: valField.setText(v.getPoolRef()); break;
        }
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(valField, gbc);

        JButton browseBtn = new JButton("Open");
        if (v.getType() == VariableType.WORDLIST) {
            gbc.gridx = 2; gbc.weightx = 0;
            panel.add(browseBtn, gbc);
        }
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
            if (chooser.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if (f.isDirectory() || f.getName().endsWith(".pld")) {
                    valField.setText(f.getAbsolutePath());
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton applyBtn = new JButton("Apply");
        JButton cancelBtn = new JButton("Cancel");
        applyBtn.addActionListener(ev -> {
            v.setType((VariableType) typeCombo.getSelectedItem());
            String val = valField.getText().trim();
            switch (v.getType()) {
                case FIXED: v.setFixedValue(val); break;
                case WORDLIST: v.setPayloadPath(val); break;
                case VARIABLE_POOL: v.setPoolRef(val); break;
            }
            v.setFilled(!val.isEmpty());
            model.fireTableDataChanged();
            dlg.dispose();
            int selRow = table.getSelectedRow();
            if (selRow >= 0) {
                Variable sv = model.getVariableAt(selRow);
                pathTypeCombo.setSelectedItem(sv.getType());
                switch (sv.getType()) {
                    case FIXED: pathValueField.setText(sv.getFixedValue()); break;
                    case WORDLIST: pathValueField.setText(sv.getPayloadPath()); break;
                    case VARIABLE_POOL: pathValueField.setText(sv.getPoolRef()); break;
                }
            }
        });
        cancelBtn.addActionListener(ev -> dlg.dispose());
        btnPanel.add(applyBtn);
        btnPanel.add(cancelBtn);
        dlg.add(panel, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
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
