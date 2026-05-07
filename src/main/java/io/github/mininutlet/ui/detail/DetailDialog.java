package io.github.mininutlet.ui.detail;

import io.github.mininutlet.common.BurpStyleButton;
import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DetailDialog extends JDialog {

    private final JTable resultTable;
    private final ResultTableModel resultModel;
    private final JTextArea requestViewer;
    private final JTextArea responseViewer;
    private final JTextArea origRequestViewer;
    private final JTextArea origResponseViewer;
    private final JLabel statusLabel;
    private JPanel stageOverviewPanel;

    public DetailDialog(Frame owner, String flowName) {
        super(owner, "Detail - " + flowName, false);
        setSize(900, 650);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        resultModel = new ResultTableModel();
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(24);
        resultTable.setAutoCreateRowSorter(true);
        resultTable.setDefaultRenderer(Object.class, new ResultCellRenderer());
        resultTable.getSelectionModel().addListSelectionListener(e -> showDetail());

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setPreferredSize(new Dimension(880, 300));

        requestViewer = createMonospacedArea();
        responseViewer = createMonospacedArea();
        origRequestViewer = createMonospacedArea();
        origResponseViewer = createMonospacedArea();

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setTopComponent(tableScroll);
        mainSplit.setResizeWeight(0.5);

        JPanel detailPanel = createDetailPanel();
        mainSplit.setBottomComponent(detailPanel);

        add(mainSplit, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel createDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTabbedPane tabPane = new JTabbedPane(JTabbedPane.TOP);

        JPanel reqPanel = new JPanel(new BorderLayout());
        reqPanel.add(new JLabel("Modified Request:"), BorderLayout.NORTH);
        reqPanel.add(new JScrollPane(requestViewer), BorderLayout.CENTER);
        tabPane.addTab("Request", reqPanel);

        JPanel respPanel = new JPanel(new BorderLayout());
        respPanel.add(new JLabel("Modified Response:"), BorderLayout.NORTH);
        respPanel.add(new JScrollPane(responseViewer), BorderLayout.CENTER);
        tabPane.addTab("Response", respPanel);

        JPanel diffPanel = new JPanel(new GridLayout(2, 2));
        JPanel origReqP = new JPanel(new BorderLayout());
        origReqP.add(new JLabel("Original Request:"), BorderLayout.NORTH);
        origReqP.add(new JScrollPane(origRequestViewer), BorderLayout.CENTER);
        diffPanel.add(origReqP);

        JPanel modReqP = new JPanel(new BorderLayout());
        modReqP.add(new JLabel("Modified Request:"), BorderLayout.NORTH);
        modReqP.add(new JScrollPane(new JTextArea()));
        diffPanel.add(modReqP);

        JPanel origRespP = new JPanel(new BorderLayout());
        origRespP.add(new JLabel("Original Response:"), BorderLayout.NORTH);
        origRespP.add(new JScrollPane(origResponseViewer), BorderLayout.CENTER);
        diffPanel.add(origRespP);

        JPanel modRespP = new JPanel(new BorderLayout());
        modRespP.add(new JLabel("Modified Response:"), BorderLayout.NORTH);
        modRespP.add(new JScrollPane(new JTextArea()));
        diffPanel.add(modRespP);

        tabPane.addTab("Diff", diffPanel);

        panel.add(tabPane, BorderLayout.CENTER);
        return panel;
    }

    private JTextArea createMonospacedArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return area;
    }

    private void showDetail() {
        int row = resultTable.getSelectedRow();
        if (row < 0) return;
        int modelRow = resultTable.convertRowIndexToModel(row);
        AttackResult result = resultModel.getResultAt(modelRow);
        if (result == null) return;

        requestViewer.setText(result.getRequest() != null ? result.getRequest() : "");
        responseViewer.setText(result.getResponse() != null ? result.getResponse() : "");

        StringBuilder varInfo = new StringBuilder("Variables: ");
        for (Map.Entry<String, String> e : result.getResolvedVariables().entrySet()) {
            varInfo.append(e.getKey()).append("=").append(e.getValue()).append("  ");
        }
        statusLabel.setText(varInfo.toString());
    }

    public void setResults(List<AttackResult> results) {
        resultModel.setResults(results);
    }

    public void showDialog() {
        setVisible(true);
    }

    private static class ResultTableModel extends AbstractTableModel {
        private final String[] columns = {"#", "Stage", "Variables", "Status", "Length", "Time", "Result"};
        private List<AttackResult> results = new ArrayList<>();

        void setResults(List<AttackResult> results) {
            this.results = results != null ? results : new ArrayList<>();
            fireTableDataChanged();
        }

        AttackResult getResultAt(int row) {
            return row >= 0 && row < results.size() ? results.get(row) : null;
        }

        @Override
        public int getRowCount() { return results.size(); }
        @Override
        public int getColumnCount() { return columns.length; }
        @Override
        public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            AttackResult r = results.get(row);
            switch (col) {
                case 0: return r.getRequestIndex() + 1;
                case 1: return r.getStageName();
                case 2:
                    StringBuilder sb = new StringBuilder();
                    for (Map.Entry<String, String> e : r.getResolvedVariables().entrySet()) {
                        sb.append(e.getKey()).append("=").append(e.getValue()).append(" ");
                    }
                    return sb.toString().trim();
                case 3: return r.getStatusCode();
                case 4: return r.getResponseLength();
                case 5: return r.getElapsedMs() + "ms";
                case 6: return r.getDetectionResult();
                default: return "";
            }
        }
    }

    private static class ResultCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            if (!isSelected && col == 6 && value instanceof DetectionResult) {
                switch ((DetectionResult) value) {
                    case CONFIRMED_INJECTION:
                        c.setBackground(new Color(255, 80, 80));
                        c.setForeground(Color.WHITE);
                        break;
                    case SUSPECTED_INJECTION:
                        c.setBackground(new Color(255, 200, 50));
                        c.setForeground(Color.BLACK);
                        break;
                    case REQUEST_FAILED:
                        c.setBackground(new Color(180, 180, 180));
                        c.setForeground(Color.BLACK);
                        break;
                    case SAFE:
                        c.setBackground(new Color(100, 220, 100));
                        c.setForeground(Color.BLACK);
                        break;
                }
            } else if (!isSelected) {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }
            return c;
        }
    }
}
