package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.Stage;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class StageTabBar extends JPanel {

    private final JTabbedPane tabbedPane;
    private final List<Stage> stages = new ArrayList<>();
    private Consumer<Stage> onStageSelected;
    private BiConsumer<Stage, Integer> onStageClosed;

    public StageTabBar() {
        setLayout(new BorderLayout());
        tabbedPane = new JTabbedPane(JTabbedPane.LEFT);
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx >= 0 && idx < stages.size() && onStageSelected != null) {
                onStageSelected.accept(stages.get(idx));
            }
        });
        add(tabbedPane, BorderLayout.CENTER);
    }

    public void setOnStageSelected(Consumer<Stage> onStageSelected) {
        this.onStageSelected = onStageSelected;
    }

    public void setOnStageClosed(BiConsumer<Stage, Integer> onStageClosed) {
        this.onStageClosed = onStageClosed;
    }

    public void addStageTab(Stage stage) {
        stages.add(stage);
        tabbedPane.addTab(stage.getName(), null);
        int idx = tabbedPane.getTabCount() - 1;
        tabbedPane.setTabComponentAt(idx, createTabComponent(stage, idx));
        tabbedPane.setSelectedIndex(idx);
    }

    public void removeStageTab(int index) {
        if (index >= 0 && index < stages.size()) {
            stages.remove(index);
            tabbedPane.removeTabAt(index);
            for (int i = 0; i < stages.size(); i++) {
                stages.get(i).setName("Stage " + (i + 1));
                tabbedPane.setTabComponentAt(i, createTabComponent(stages.get(i), i));
            }
        }
    }

    public void closeStageTab(Stage stage, int index) {
        if (stages.size() <= 1) {
            stage.setRawRequest(null);
            stage.setRawResponse(null);
            stage.getVariables().clear();
            stage.getExtractionRules().clear();
            tabbedPane.setTabComponentAt(index, createTabComponent(stage, index));
            if (onStageSelected != null) {
                onStageSelected.accept(stage);
            }
            return;
        }
        removeStageTab(index);
        refreshStageNames();
    }

    public void clear() {
        stages.clear();
        tabbedPane.removeAll();
    }

    public Stage getSelectedStage() {
        int idx = tabbedPane.getSelectedIndex();
        return idx >= 0 && idx < stages.size() ? stages.get(idx) : null;
    }

    public void selectStage(Stage stage) {
        int idx = stages.indexOf(stage);
        if (idx >= 0) {
            tabbedPane.setSelectedIndex(idx);
        }
    }

    public void refreshStageNames() {
        for (int i = 0; i < stages.size(); i++) {
            stages.get(i).setName("Stage " + (i + 1));
            tabbedPane.setTabComponentAt(i, createTabComponent(stages.get(i), i));
        }
    }

    private JPanel createTabComponent(Stage stage, int index) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        panel.setOpaque(false);
        JLabel label = new JLabel(stage.getName());
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        panel.add(label);

        JButton closeBtn = new JButton("\u2715");
        closeBtn.setPreferredSize(new Dimension(16, 16));
        closeBtn.setMargin(new Insets(0, 0, 0, 0));
        closeBtn.setFont(closeBtn.getFont().deriveFont(closeBtn.getFont().getSize() * 0.75f));
        closeBtn.setUI(new BasicButtonUI());
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusable(false);
        closeBtn.addActionListener(e -> {
            if (onStageClosed != null) onStageClosed.accept(stage, index);
        });
        panel.add(closeBtn);
        return panel;
    }

    public List<Stage> getStages() {
        return new ArrayList<>(stages);
    }
}
