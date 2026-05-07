package io.github.mininutlet.ui.panel;

import io.github.mininutlet.core.ResponseExtractor;
import io.github.mininutlet.model.ExtractType;
import io.github.mininutlet.model.ExtractionRule;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExtractionRulePanel extends JPanel {

    private final JTable table;
    private final ExtractionTableModel model;
    private final ResponseExtractor extractor = new ResponseExtractor();
    private static final Dimension BTN_SIZE = new Dimension(110, 26);
    private List<String> availableStages = new ArrayList<>();

    public ExtractionRulePanel() {
        setLayout(new BorderLayout(5, 0));

        model = new ExtractionTableModel();
        table = new JTable(model);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(1).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(1).setCellEditor(new ButtonEditor());
        table.getColumnModel().getColumn(1).setMaxWidth(80);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(320, 200));
        add(scrollPane, BorderLayout.CENTER);

        JPanel leftBtnPanel = new JPanel();
        leftBtnPanel.setLayout(new BoxLayout(leftBtnPanel, BoxLayout.Y_AXIS));
        leftBtnPanel.setPreferredSize(new Dimension(120, 80));

        JButton addBtn = new JButton("Add");
        addBtn.setPreferredSize(BTN_SIZE); addBtn.setMinimumSize(BTN_SIZE); addBtn.setMaximumSize(BTN_SIZE);
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.addActionListener(e -> showAddRuleDialog());
        leftBtnPanel.add(addBtn);
        leftBtnPanel.add(Box.createVerticalStrut(3));

        JButton removeBtn = new JButton("Remove");
        removeBtn.setPreferredSize(BTN_SIZE); removeBtn.setMinimumSize(BTN_SIZE); removeBtn.setMaximumSize(BTN_SIZE);
        removeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        removeBtn.addActionListener(e -> { int row = table.getSelectedRow(); if (row >= 0) model.removeRule(row); });
        leftBtnPanel.add(removeBtn);

        add(leftBtnPanel, BorderLayout.WEST);
    }

    public void setAvailableStages(List<String> stages) {
        this.availableStages = stages != null ? stages : new ArrayList<>();
    }

    private void showAddRuleDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Extraction Rule", true);
        dlg.setSize(440, 360);
        dlg.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> stageCombo = new JComboBox<>(availableStages.toArray(new String[0]));
        JTextField varField = new JTextField(15);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"REGEX","JSONPATH","XPATH","HEADER","COOKIE"});
        JTextField exprField = new JTextField(20);
        JTextArea previewArea = new JTextArea(3, 20);
        previewArea.setEditable(false);

        javax.swing.Timer debounceTimer = new javax.swing.Timer(500, null);
        debounceTimer.setRepeats(false);
        exprField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void schedule() { debounceTimer.restart(); }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { schedule(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { schedule(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { schedule(); }
        });
        debounceTimer.addActionListener(ev -> {
            String expr = exprField.getText().trim();
            ExtractType type = ExtractType.valueOf((String) typeCombo.getSelectedItem());
            String varName = varField.getText().trim();
            if (expr.isEmpty() || varName.isEmpty()) { previewArea.setText(""); return; }
            try {
                ExtractionRule tempRule = new ExtractionRule(varName, type, expr, "");
                String sample = getStageBaselineResponse((String) stageCombo.getSelectedItem());
                if (sample != null && !sample.isEmpty()) {
                    var vars = extractor.extract(sample, Collections.singletonList(tempRule), sample);
                    previewArea.setText(vars.getOrDefault(varName, "(no match)"));
                } else {
                    previewArea.setText("(no response available for preview)");
                }
            } catch (Exception ex) {
                previewArea.setText("(expression error)");
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Variable Name"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(varField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Stage"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(stageCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(new JLabel("Type"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panel.add(new JLabel("Expression"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(exprField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panel.add(new JLabel("Preview"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(new JScrollPane(previewArea), gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("Apply");
        JButton cancelBtn = new JButton("Cancel");
        okBtn.addActionListener(ev -> {
            String varName = varField.getText().trim();
            String expr = exprField.getText().trim();
            if (varName.isEmpty() || expr.isEmpty()) { return; }
            debounceTimer.stop();
            ExtractType type = ExtractType.valueOf((String) typeCombo.getSelectedItem());
            String stage = (String) stageCombo.getSelectedItem();
            model.addRule(new ExtractionRule(varName, type, expr, stage != null ? stage : ""));
            dlg.dispose();
        });
        cancelBtn.addActionListener(ev -> { debounceTimer.stop(); dlg.dispose(); });
        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        dlg.add(panel, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private String getStageBaselineResponse(String stageName) {
        return null;
    }

    public void setRules(List<ExtractionRule> rules) { model.setRules(rules); }
    public List<ExtractionRule> getRules() { return model.getRules(); }

    private class ExtractionTableModel extends AbstractTableModel {
        private final String[] columns = {"Variable", "Preview", "Stage", "Type", "Expression"};
        private List<ExtractionRule> rules = new ArrayList<>();
        void setRules(List<ExtractionRule> r) { this.rules = r != null ? r : new ArrayList<>(); fireTableDataChanged(); }
        List<ExtractionRule> getRules() { return rules; }
        ExtractionRule getRuleAt(int row) { return rules.get(row); }
        void addRule(ExtractionRule rule) { rules.add(rule); fireTableRowsInserted(rules.size()-1, rules.size()-1); }
        void removeRule(int row) { rules.remove(row); fireTableRowsDeleted(row, row); }
        @Override public int getRowCount() { return rules.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public boolean isCellEditable(int row, int col) { return col == 1; }
        @Override public Object getValueAt(int row, int col) {
            ExtractionRule r = rules.get(row);
            switch (col) {
                case 0: return r.getVariableName();
                case 1: return "Preview";
                case 2: return r.getStageName();
                case 3: return r.getType().name();
                case 4: return r.getExpression();
                default: return "";
            }
        }
        @Override public void setValueAt(Object v, int row, int col) {
            if (col == 1) fireTableCellUpdated(row, col);
        }
    }

    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSel, boolean hasFocus, int row, int col) {
            setText(value != null ? value.toString() : "Preview");
            return this;
        }
    }

    private class ButtonEditor extends DefaultCellEditor {
        private JButton btn;
        private int currentRow;

        public ButtonEditor() {
            super(new JCheckBox());
            btn = new JButton();
            btn.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int col) {
            currentRow = row;
            btn.setText(value != null ? value.toString() : "Preview");
            return btn;
        }

        @Override
        public Object getCellEditorValue() {
            ExtractionRule rule = model.getRuleAt(currentRow);
            if (rule != null) showPreviewDialog(rule);
            return "Preview";
        }
    }

    private void showPreviewDialog(ExtractionRule rule) {
        JTextArea inputArea = new JTextArea(10, 50);
        inputArea.setText("Paste a sample response here...");
        JTextArea resultArea = new JTextArea(3, 50);
        resultArea.setEditable(false);
        JPanel mainPanel = new JPanel(new BorderLayout(0, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mainPanel.add(new JLabel("Sample Response:"), BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Extracted Value"));
        resultPanel.add(new JScrollPane(resultArea));
        mainPanel.add(resultPanel, BorderLayout.SOUTH);
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Preview: " + rule.getVariableName(), Dialog.ModalityType.MODELESS);
        dialog.setSize(600, 400);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton extractBtn = new JButton("Extract");
        extractBtn.addActionListener(ev -> {
            var vars = extractor.extract(inputArea.getText(), Collections.singletonList(rule), inputArea.getText());
            resultArea.setText(vars.getOrDefault(rule.getVariableName(), "(no match)"));
        });
        btnPanel.add(extractBtn);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(ev -> dialog.dispose());
        btnPanel.add(closeBtn);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
