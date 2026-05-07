package io.github.mininutlet.ui.progress;

import io.github.mininutlet.common.BurpStyleButton;
import io.github.mininutlet.model.AttackResult;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Method;

public class ProgressDialog extends JDialog {

    private final JProgressBar progressBar;
    private final JLabel statsLabel;
    private final JLabel elapsedLabel;
    private final JButton pauseBtn;
    private final JButton stopBtn;
    private final JButton detailBtn;
    private final JTextArea logArea;
    private int totalRequests;
    private int completedRequests;
    private int confirmedCount;
    private int suspectedCount;
    private int failedCount;
    private int safeCount;
    private long startTime;
    private boolean paused;

    public ProgressDialog(Frame owner, String flowName) {
        super(owner, "Attack - " + flowName, false);
        setSize(500, 350);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(400, 25));

        statsLabel = new JLabel("Ready...");
        statsLabel.setFont(statsLabel.getFont().deriveFont(Font.PLAIN, 12));

        elapsedLabel = new JLabel("Elapsed: 00:00 | ETA: --:--");
        elapsedLabel.setFont(elapsedLabel.getFont().deriveFont(Font.PLAIN, 11));

        logArea = new JTextArea(8, 40);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));

        pauseBtn = new JButton("Pause");
        stopBtn = new JButton("Stop");
        detailBtn = new JButton("View Detail");
        detailBtn.setEnabled(false);

        BurpStyleButton.equalizeWidth(pauseBtn, stopBtn, detailBtn);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 2, 2));
        infoPanel.add(statsLabel);
        infoPanel.add(elapsedLabel);
        infoPanel.add(progressBar);
        centerPanel.add(infoPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPanel.add(pauseBtn);
        btnPanel.add(stopBtn);
        btnPanel.add(detailBtn);

        add(centerPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public void setOnPause(Runnable callback) {
        pauseBtn.addActionListener(e -> {
            paused = !paused;
            pauseBtn.setText(paused ? "Resume" : "Pause");
            callback.run();
        });
    }

    public void setOnStop(Runnable callback) {
        stopBtn.addActionListener(e -> callback.run());
    }

    public void setOnViewDetail(Runnable callback) {
        detailBtn.addActionListener(e -> callback.run());
        for (java.awt.event.ActionListener al : detailBtn.getActionListeners()) {
            detailBtn.removeActionListener(al);
        }
        detailBtn.addActionListener(e -> callback.run());
    }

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

            logArea.append(String.format("#%d [%s] %d %s%n",
                    result.getRequestIndex(), result.getStageName(),
                    result.getStatusCode(), result.getDetectionResult().getLabel()));
        });
    }

    public void onComplete() {
        SwingUtilities.invokeLater(() -> {
            progressBar.setString("Complete");
            pauseBtn.setEnabled(false);
            stopBtn.setEnabled(false);
            detailBtn.setEnabled(true);
        });
    }

    public void onError(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("ERROR: " + message + "\n");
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

        if (done > 0) {
            long etaMs = (elapsedMs * (long) total / done) - elapsedMs;
            long etaSecs = etaMs / 1000;
            long etaMin = etaSecs / 60;
            etaSecs %= 60;
            return elapsed + String.format(" | ETA: %02d:%02d", etaMin, etaSecs);
        }
        return elapsed + " | ETA: --:--";
    }

    public void disposeDialog() {
        setVisible(false);
        dispose();
    }
}
