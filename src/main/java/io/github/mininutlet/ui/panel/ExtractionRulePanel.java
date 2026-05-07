package io.github.mininutlet.ui.panel;

import io.github.mininutlet.common.BurpStyleButton;
import io.github.mininutlet.core.ResponseExtractor;
import io.github.mininutlet.model.ExtractType;
import io.github.mininutlet.model.ExtractionRule;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExtractionRulePanel extends JPanel {

    private final JTable table;
    private final ExtractionTableModel model;
    private final ResponseExtractor extractor = new ResponseExtractor();

    public ExtractionRulePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Extraction Rules"));

        model = new ExtractionTableModel();
        table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(300, 80));
        add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 2));

        BurpStyleButton addBtn = new BurpStyleButton("+ Add Rule");
        addBtn.setPreferredSize(new Dimension(90, 24));
        addBtn.addActionListener(e -> addRule());
        btnPanel.add(addBtn);

        BurpStyleButton removeBtn = new BurpStyleButton("- Remove");
        removeBtn.setPreferredSize(new Dimension(90, 24));
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                model.removeRule(row);
            }
        });
        btnPanel.add(removeBtn);

        BurpStyleButton previewBtn = new BurpStyleButton("Preview");
        previewBtn.setPreferredSize(new Dimension(80, 24));
        previewBtn.addActionListener(e -> showPreview());
        btnPanel.add(previewBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void addRule() {
        String[] types = {"REGEX", "JSONPATH", "XPATH", "HEADER", "COOKIE"};
        String type = (String) JOptionPane.showInputDialog(this,
                "Select extraction type:", "Add Extraction Rule",
                JOptionPane.PLAIN_MESSAGE, null, types, types[0]);
        if (type == null) return;

        String varName = JOptionPane.showInputDialog(this, "Variable name:");
        if (varName == null || varName.trim().isEmpty()) return;

        String expr = JOptionPane.showInputDialog(this, "Expression:");
        if (expr == null || expr.trim().isEmpty()) return;

        ExtractionRule rule = new ExtractionRule(varName.trim(), ExtractType.valueOf(type), expr.trim());
        model.addRule(rule);
    }

    private void showPreview() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a rule first", "Preview", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        ExtractionRule rule = model.getRuleAt(row);

        JTextArea inputArea = new JTextArea(10, 50);
        inputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        inputArea.setText("Paste a sample response here...");

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Sample Response:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        JTextArea resultArea = new JTextArea(3, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Extracted Value"));
        resultPanel.add(new JScrollPane(resultArea));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 5));
        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(resultPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Preview: " + rule.getVariableName(), Dialog.ModalityType.MODELESS);
        dialog.setSize(600, 400);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        BurpStyleButton extractBtn = new BurpStyleButton("Extract");
        extractBtn.addActionListener(ev -> {
            String input = inputArea.getText();
            var vars = extractor.extract(input, Collections.singletonList(rule), input);
            String value = vars.getOrDefault(rule.getVariableName(), "(no match)");
            resultArea.setText(value);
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

    public void setRules(List<ExtractionRule> rules) {
        model.setRules(rules);
    }

    public List<ExtractionRule> getRules() {
        return model.getRules();
    }

    private static class ExtractionTableModel extends AbstractTableModel {
        private final String[] columns = {"Variable", "Type", "Expression"};
        private List<ExtractionRule> rules = new ArrayList<>();

        void setRules(List<ExtractionRule> rules) {
            this.rules = rules != null ? rules : new ArrayList<>();
            fireTableDataChanged();
        }

        List<ExtractionRule> getRules() { return rules; }
        ExtractionRule getRuleAt(int row) { return rules.get(row); }
        void addRule(ExtractionRule rule) { rules.add(rule); fireTableRowsInserted(rules.size() - 1, rules.size() - 1); }
        void removeRule(int row) { rules.remove(row); fireTableRowsDeleted(row, row); }

        @Override
        public int getRowCount() { return rules.size(); }
        @Override
        public int getColumnCount() { return columns.length; }
        @Override
        public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            ExtractionRule r = rules.get(row);
            switch (col) {
                case 0: return r.getVariableName();
                case 1: return r.getType().name();
                case 2: return r.getExpression();
                default: return "";
            }
        }
    }
}
