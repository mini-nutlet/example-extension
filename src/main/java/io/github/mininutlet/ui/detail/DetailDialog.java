package io.github.mininutlet.ui.detail;

import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;
import io.github.mininutlet.model.Flow;
import io.github.mininutlet.model.Stage;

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
    private final JTextArea modRequestViewer;
    private final JTextArea modResponseViewer;
    private final JTextArea origRequestViewer;
    private final JTextArea origResponseViewer;
    private final JLabel statusLabel;
    private final JTable stageOverviewTable;
    private final StageOverviewModel stageOverviewModel;
    private Flow flow;

    public DetailDialog(Frame owner, String flowName) {
        super(owner, "Detail - " + flowName, false);
        setSize(950, 700);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        resultModel = new ResultTableModel();
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(24);
        resultTable.setAutoCreateRowSorter(true);
        resultTable.setDefaultRenderer(Object.class, new ResultCellRenderer());
        resultTable.getSelectionModel().addListSelectionListener(e -> showDetail());

        JScrollPane tableScroll = new JScrollPane(resultTable);

        modRequestViewer = createMonospacedArea();
        modResponseViewer = createMonospacedArea();
        origRequestViewer = createMonospacedArea();
        origResponseViewer = createMonospacedArea();

        stageOverviewModel = new StageOverviewModel();
        stageOverviewTable = new JTable(stageOverviewModel);
        stageOverviewTable.setRowHeight(22);
        stageOverviewTable.getSelectionModel().addListSelectionListener(e -> showStageDetail());

        JPanel detailPanel = createDetailPanel();
        JPanel stagePanel = createStagePanel();

        JTabbedPane bottomTab = new JTabbedPane(JTabbedPane.BOTTOM);
        bottomTab.addTab("Request/Response", detailPanel);
        bottomTab.addTab("Diff (Original vs Modified)", createDiffPanel());

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setTopComponent(tableScroll);
        mainSplit.setResizeWeight(0.45);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(stagePanel, BorderLayout.WEST);
        bottomPanel.add(bottomTab, BorderLayout.CENTER);
        mainSplit.setBottomComponent(bottomPanel);

        add(mainSplit, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void setFlow(Flow flow) {
        this.flow = flow;
    }

    private JPanel createStagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(180, 150));
        panel.setBorder(BorderFactory.createTitledBorder("Stage Chain"));
        JScrollPane scroll = new JScrollPane(stageOverviewTable);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDetailPanel() {
        JTabbedPane tabPane = new JTabbedPane(JTabbedPane.TOP);
        JPanel reqPanel = new JPanel(new BorderLayout());
        reqPanel.add(new JLabel("Modified Request:"), BorderLayout.NORTH);
        reqPanel.add(new JScrollPane(modRequestViewer), BorderLayout.CENTER);
        tabPane.addTab("Request", reqPanel);

        JPanel respPanel = new JPanel(new BorderLayout());
        respPanel.add(new JLabel("Modified Response:"), BorderLayout.NORTH);
        respPanel.add(new JScrollPane(modResponseViewer), BorderLayout.CENTER);
        tabPane.addTab("Response", respPanel);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(tabPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDiffPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 3, 3));

        JSplitPane reqSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        JPanel origReqP = new JPanel(new BorderLayout());
        origReqP.add(new JLabel("Original Request (baseline):"), BorderLayout.NORTH);
        origReqP.add(new JScrollPane(origRequestViewer), BorderLayout.CENTER);
        reqSplit.setLeftComponent(origReqP);

        JPanel modReqP = new JPanel(new BorderLayout());
        modReqP.add(new JLabel("Modified Request:"), BorderLayout.NORTH);
        modReqP.add(new JScrollPane(modRequestViewer), BorderLayout.CENTER);
        reqSplit.setRightComponent(modReqP);
        reqSplit.setResizeWeight(0.5);

        JSplitPane respSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        JPanel origRespP = new JPanel(new BorderLayout());
        origRespP.add(new JLabel("Original Response (baseline):"), BorderLayout.NORTH);
        origRespP.add(new JScrollPane(origResponseViewer), BorderLayout.CENTER);
        respSplit.setLeftComponent(origRespP);

        JPanel modRespP = new JPanel(new BorderLayout());
        modRespP.add(new JLabel("Modified Response:"), BorderLayout.NORTH);
        modRespP.add(new JScrollPane(modResponseViewer), BorderLayout.CENTER);
        respSplit.setRightComponent(modRespP);
        respSplit.setResizeWeight(0.5);

        panel.add(reqSplit);
        panel.add(respSplit);
        return panel;
    }

    private JTextArea createMonospacedArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, area.getFont().getSize()));
        return area;
    }

    private void showDetail() {
        int row = resultTable.getSelectedRow();
        if (row < 0) return;
        int modelRow = resultTable.convertRowIndexToModel(row);
        AttackResult result = resultModel.getResultAt(modelRow);
        if (result == null) return;

        modRequestViewer.setText(result.getRequest() != null ? result.getRequest() : "");
        modResponseViewer.setText(result.getResponse() != null ? result.getResponse() : "");

        if (flow != null) {
            for (Stage s : flow.getStages()) {
                if (s.getId().equals(result.getStageId())) {
                    origRequestViewer.setText(s.getRawRequest() != null ? s.getRawRequest() : "");
                    origResponseViewer.setText(s.getRawResponse() != null ? s.getRawResponse() : "");
                    break;
                }
            }
        }

        StringBuilder varInfo = new StringBuilder("Variables: ");
        for (Map.Entry<String, String> e : result.getResolvedVariables().entrySet()) {
            varInfo.append(e.getKey()).append("=").append(e.getValue()).append("  ");
        }
        statusLabel.setText(varInfo.toString());

        buildStageOverview(result);
    }

    private void buildStageOverview(AttackResult result) {
        stageOverviewModel.clear();
        if (flow == null) return;
        for (Stage s : flow.getStages()) {
            boolean isTarget = s.getId().equals(result.getStageId());
            String request = result.getRequest();
            String response = result.getResponse();
            int status = result.getStatusCode();
            long len = result.getResponseLength();
            long time = result.getElapsedMs();
            stageOverviewModel.addRow(s.getName(), request != null ? extractMethod(request) : "-",
                    status, len, time, isTarget);
        }
    }

    private void showStageDetail() {
        int row = stageOverviewTable.getSelectedRow();
        if (row < 0) return;
        // Currently, stage detail shows the same data as the main detail
    }

    private String extractMethod(String request) {
        if (request == null || request.isEmpty()) return "-";
        int space = request.indexOf(' ');
        return space > 0 ? request.substring(0, space) : request;
    }

    public void setResults(List<AttackResult> results) {
        resultModel.setResults(results);
    }

    public void showDialog() {
        setVisible(true);
    }

    private static class StageOverviewModel extends AbstractTableModel {
        private final String[] cols = {"Stage", "Method", "Status", "Length", "Time"};
        private final List<Object[]> rows = new ArrayList<>();

        void clear() { rows.clear(); fireTableDataChanged(); }

        void addRow(String stage, String method, int status, long len, long time, boolean highlight) {
            rows.add(new Object[]{stage, method, status, len, time + "ms", highlight});
            fireTableRowsInserted(rows.size() - 1, rows.size() - 1);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) { return rows.get(r)[c]; }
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

        @Override public int getRowCount() { return results.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }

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
