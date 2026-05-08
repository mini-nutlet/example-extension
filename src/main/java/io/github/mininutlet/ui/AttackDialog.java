package io.github.mininutlet.ui;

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

public class AttackDialog extends JDialog {

    private final JProgressBar progressBar;
    private final JLabel statsLabel;
    private final JLabel elapsedLabel;
    private final JButton pauseBtn;
    private final JButton stopBtn;

    private final JTabbedPane centerTab;
    private final JTable resultTable;
    private final ResultTableModel resultModel;
    private final JTable stageOverviewTable;
    private final StageOverviewModel stageOverviewModel;
    private final JTextArea requestViewer;
    private final JTextArea responseViewer;
    private final JTextArea origRequestViewer;
    private final JTextArea origResponseViewer;
    private final JTextArea modDiffRequestViewer;
    private final JTextArea modDiffResponseViewer;
    private final JTabbedPane reqRespTab;

    private int totalRequests;
    private int completedRequests;
    private int confirmedCount;
    private int suspectedCount;
    private int failedCount;
    private int safeCount;
    private long startTime;
    private boolean paused;
    private Flow flow;

    private Runnable onPause;
    private Runnable onStop;

    public AttackDialog(Frame owner, String flowName) {
        super(owner, "Attack - " + flowName, false);
        setSize(950, 700);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // --- Progress area (NORTH) ---
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(400, 22));

        statsLabel = new JLabel("Ready...");
        elapsedLabel = new JLabel("Elapsed: 00:00 | ETA: --:--");

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 2, 2));
        infoPanel.add(elapsedLabel);
        infoPanel.add(statsLabel);
        infoPanel.add(progressBar);
        progressPanel.add(infoPanel, BorderLayout.CENTER);
        add(progressPanel, BorderLayout.NORTH);

        // --- Center: Results + Detail tabs ---
        centerTab = new JTabbedPane(JTabbedPane.TOP);

        // Results tab
        resultModel = new ResultTableModel();
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(24);
        resultTable.setAutoCreateRowSorter(true);
        resultTable.setDefaultRenderer(Object.class, new ResultCellRenderer());
        resultTable.getSelectionModel().addListSelectionListener(e -> showDetailInTab());
        centerTab.addTab("Results", new JScrollPane(resultTable));

        // Detail tab
        requestViewer = createMonospacedArea();
        responseViewer = createMonospacedArea();
        origRequestViewer = createMonospacedArea();
        origResponseViewer = createMonospacedArea();
        modDiffRequestViewer = createMonospacedArea();
        modDiffResponseViewer = createMonospacedArea();

        JPanel detailPanel = new JPanel(new BorderLayout(5, 5));

        stageOverviewModel = new StageOverviewModel();
        stageOverviewTable = new JTable(stageOverviewModel);
        stageOverviewTable.setRowHeight(22);
        stageOverviewTable.getSelectionModel().addListSelectionListener(e -> showStageDetail());
        JPanel stagePanel = new JPanel(new BorderLayout());
        stagePanel.setBorder(BorderFactory.createTitledBorder("Stage Chain"));
        stagePanel.add(new JScrollPane(stageOverviewTable));
        detailPanel.add(stagePanel, BorderLayout.NORTH);

        reqRespTab = new JTabbedPane(JTabbedPane.TOP);
        reqRespTab.addTab("Request", new JScrollPane(requestViewer));
        reqRespTab.addTab("Response", new JScrollPane(responseViewer));

        JPanel diffPanel = new JPanel(new GridLayout(2, 1));
        JSplitPane reqSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        JPanel origReqP = new JPanel(new BorderLayout());
        origReqP.add(new JLabel("Original Request"), BorderLayout.NORTH);
        origReqP.add(new JScrollPane(origRequestViewer), BorderLayout.CENTER);
        reqSplit.setLeftComponent(origReqP);
        JPanel modReqP = new JPanel(new BorderLayout());
        modReqP.add(new JLabel("Modified Request"), BorderLayout.NORTH);
        modReqP.add(new JScrollPane(modDiffRequestViewer), BorderLayout.CENTER);
        reqSplit.setRightComponent(modReqP);
        reqSplit.setResizeWeight(0.5);

        JSplitPane respSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        JPanel origRespP = new JPanel(new BorderLayout());
        origRespP.add(new JLabel("Original Response"), BorderLayout.NORTH);
        origRespP.add(new JScrollPane(origResponseViewer), BorderLayout.CENTER);
        respSplit.setLeftComponent(origRespP);
        JPanel modRespP = new JPanel(new BorderLayout());
        modRespP.add(new JLabel("Modified Response"), BorderLayout.NORTH);
        modRespP.add(new JScrollPane(modDiffResponseViewer), BorderLayout.CENTER);
        respSplit.setRightComponent(modRespP);
        respSplit.setResizeWeight(0.5);
        diffPanel.add(reqSplit);
        diffPanel.add(respSplit);
        reqRespTab.addTab("Diff", diffPanel);

        detailPanel.add(reqRespTab, BorderLayout.CENTER);
        centerTab.addTab("Detail", detailPanel);

        add(centerTab, BorderLayout.CENTER);

        // --- Control buttons (SOUTH) ---
        pauseBtn = new JButton("Pause");
        pauseBtn.addActionListener(e -> {
            paused = !paused;
            pauseBtn.setText(paused ? "Resume" : "Pause");
            if (onPause != null) onPause.run();
        });

        stopBtn = new JButton("Stop");
        stopBtn.addActionListener(e -> {
            if (onStop != null) onStop.run();
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPanel.add(pauseBtn);
        btnPanel.add(stopBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JTextArea createMonospacedArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        return area;
    }

    public void setFlow(Flow flow) {
        this.flow = flow;
    }

    public void setOnPause(Runnable callback) { this.onPause = callback; }
    public void setOnStop(Runnable callback) { this.onStop = callback; }

    public void setTotal(int total) {
        this.totalRequests = total;
        SwingUtilities.invokeLater(() -> {
            progressBar.setMaximum(total);
            progressBar.setValue(0);
        });
    }

    public void updateProgress(int completed, int total, AttackResult result) {
        SwingUtilities.invokeLater(() -> {
            this.completedRequests = completed;
            progressBar.setValue(completed);
            progressBar.setString(completed + " / " + totalRequests);

            switch (result.getDetectionResult()) {
                case CONFIRMED_INJECTION: confirmedCount++; break;
                case SUSPECTED_INJECTION: suspectedCount++; break;
                case REQUEST_FAILED: failedCount++; break;
                case SAFE: safeCount++; break;
            }

            statsLabel.setText(String.format("Completed: %d/%d | Confirmed: %d | Suspected: %d | Failed: %d | Safe: %d",
                    completed, totalRequests, confirmedCount, suspectedCount, failedCount, safeCount));

            long elapsed = System.currentTimeMillis() - startTime;
            elapsedLabel.setText(formatElapsed(elapsed, completed, totalRequests));

            resultModel.addResult(result);
        });
    }

    public void onComplete() {
        SwingUtilities.invokeLater(() -> {
            progressBar.setString("Complete");
            pauseBtn.setEnabled(false);
            stopBtn.setEnabled(false);
        });
    }

    public void onError(String message) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setString("Error");
            pauseBtn.setEnabled(false);
        });
    }

    public void startClock() {
        this.startTime = System.currentTimeMillis();
        this.confirmedCount = 0;
        this.suspectedCount = 0;
        this.failedCount = 0;
        this.safeCount = 0;
    }

    private String formatElapsed(long elapsedMs, int done, int total) {
        long secs = elapsedMs / 1000;
        long min = secs / 60;
        secs %= 60;
        String elapsed = String.format("Elapsed: %02d:%02d", min, secs);
        if (done > 0 && total > 0) {
            long etaMs = (elapsedMs * (long) total / done) - elapsedMs;
            long etaSecs = etaMs / 1000;
            long etaMin = etaSecs / 60;
            etaSecs %= 60;
            return elapsed + String.format(" | ETA: %02d:%02d", etaMin, etaSecs);
        }
        return elapsed + " | ETA: --:--";
    }

    private void showDetailInTab() {
        int row = resultTable.getSelectedRow();
        if (row < 0) return;
        int modelRow = resultTable.convertRowIndexToModel(row);
        AttackResult result = resultModel.getResultAt(modelRow);
        if (result == null) return;

        requestViewer.setText(result.getRequest() != null ? result.getRequest() : "");
        responseViewer.setText(result.getResponse() != null ? result.getResponse() : "");

        modDiffRequestViewer.setText(result.getRequest() != null ? result.getRequest() : "");
        modDiffResponseViewer.setText(result.getResponse() != null ? result.getResponse() : "");

        if (flow != null) {
            for (Stage s : flow.getStages()) {
                if (s.getId().equals(result.getStageId())) {
                    origRequestViewer.setText(s.getRawRequest() != null ? s.getRawRequest().toString() : "");
                    origResponseViewer.setText(s.getRawResponse() != null ? s.getRawResponse().toString() : "");
                    break;
                }
            }
        }

        stageOverviewModel.clear();
        if (flow != null) {
            for (Stage s : flow.getStages()) {
                boolean isTarget = s.getId().equals(result.getStageId());
                stageOverviewModel.addRow(s.getName(),
                        result.getRequest() != null ? extractMethod(result.getRequest()) : "-",
                        result.getStatusCode(),
                        result.getResponseLength(),
                        result.getElapsedMs(),
                        isTarget);
            }
        }
        centerTab.setSelectedIndex(1);
    }

    private void showStageDetail() {
        // Currently shows same data as main detail
    }

    private String extractMethod(String request) {
        if (request == null || request.isEmpty()) return "-";
        int space = request.indexOf(' ');
        return space > 0 ? request.substring(0, space) : request;
    }

    // --- Table Models ---

    private static class ResultTableModel extends AbstractTableModel {
        private final String[] columns = {"#", "Stage", "Variables", "Status", "Length", "Time", "Result"};
        private List<AttackResult> results = new ArrayList<>();

        void addResult(AttackResult r) { results.add(r); fireTableRowsInserted(results.size()-1, results.size()-1); }
        AttackResult getResultAt(int row) { return row >= 0 && row < results.size() ? results.get(row) : null; }

        @Override public int getRowCount() { return results.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override
        public Object getValueAt(int row, int col) {
            AttackResult r = results.get(row);
            switch (col) {
                case 0: return r.getRequestIndex() + 1;
                case 1: return r.getStageName();
                case 2: StringBuilder sb = new StringBuilder();
                    for (Map.Entry<String, String> e : r.getResolvedVariables().entrySet())
                        sb.append(e.getKey()).append("=").append(e.getValue()).append(" ");
                    return sb.toString().trim();
                case 3: return r.getStatusCode();
                case 4: return r.getResponseLength();
                case 5: return r.getElapsedMs() + "ms";
                case 6: return r.getDetectionResult();
                default: return "";
            }
        }
    }

    private static class StageOverviewModel extends AbstractTableModel {
        private final String[] cols = {"Stage", "Method", "Status", "Length", "Time"};
        private final List<Object[]> rows = new ArrayList<>();
        void clear() { rows.clear(); fireTableDataChanged(); }
        void addRow(String stage, String method, int status, long len, long time, boolean highlight) {
            rows.add(new Object[]{stage, method, status, len, time + "ms", highlight});
            fireTableRowsInserted(rows.size()-1, rows.size()-1);
        }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) { return rows.get(r)[c]; }
    }

    private static class ResultCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            if (!isSelected && col == 6 && value instanceof DetectionResult) {
                switch ((DetectionResult) value) {
                    case CONFIRMED_INJECTION:
                        c.setBackground(new Color(255, 80, 80)); c.setForeground(Color.WHITE); break;
                    case SUSPECTED_INJECTION:
                        c.setBackground(new Color(255, 200, 50)); c.setForeground(Color.BLACK); break;
                    case REQUEST_FAILED:
                        c.setBackground(new Color(180, 180, 180)); c.setForeground(Color.BLACK); break;
                    case SAFE:
                        c.setBackground(new Color(100, 220, 100)); c.setForeground(Color.BLACK); break;
                }
            } else if (!isSelected) {
                c.setBackground(Color.WHITE); c.setForeground(Color.BLACK);
            }
            return c;
        }
    }
}
