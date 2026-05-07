package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.Flow;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FlowTabBar extends JPanel {

    private final JTabbedPane tabbedPane;
    private final List<Flow> flows = new ArrayList<>();
    private Consumer<Flow> onFlowSelected;
    private Consumer<Flow> onFlowClosed;
    private Runnable onFlowAdded;

    public FlowTabBar() {
        setLayout(new BorderLayout());
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            int flowCount = flows.size();
            if (idx == flowCount) {
                tabbedPane.setSelectedIndex(Math.max(0, flowCount - 1));
                if (onFlowAdded != null) onFlowAdded.run();
                return;
            }
            if (idx >= 0 && idx < flowCount && onFlowSelected != null) {
                onFlowSelected.accept(flows.get(idx));
            }
        });
        add(tabbedPane, BorderLayout.CENTER);
        addAddTab();
    }

    private void addAddTab() {
        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tabPanel.setOpaque(false);
        JButton addBtn = new JButton("+");
        addBtn.setPreferredSize(new Dimension(20, 20));
        addBtn.setMargin(new Insets(0, 0, 0, 0));
        addBtn.setUI(new BasicButtonUI());
        addBtn.setContentAreaFilled(false);
        addBtn.setBorderPainted(false);
        addBtn.setFocusable(false);
        addBtn.setToolTipText("Add New Flow");
        addBtn.addActionListener(e -> {
            if (onFlowAdded != null) onFlowAdded.run();
        });
        tabPanel.add(addBtn);
        int idx = tabbedPane.getTabCount();
        tabbedPane.addTab(null, null);
        tabbedPane.setTabComponentAt(idx, tabPanel);
    }

    public void setOnFlowSelected(Consumer<Flow> onFlowSelected) {
        this.onFlowSelected = onFlowSelected;
    }

    public void setOnFlowClosed(Consumer<Flow> onFlowClosed) {
        this.onFlowClosed = onFlowClosed;
    }

    public void setOnFlowAdded(Runnable onFlowAdded) {
        this.onFlowAdded = onFlowAdded;
    }

    public void addFlowTab(Flow flow) {
        flows.add(flow);
        int insertAt = tabbedPane.getTabCount() - 1;
        tabbedPane.insertTab(flow.getName(), null, null, null, insertAt);
        tabbedPane.setTabComponentAt(insertAt, createTabComponent(flow));
        tabbedPane.setSelectedIndex(insertAt);
    }

    public void removeFlowTab(Flow flow) {
        int idx = flows.indexOf(flow);
        if (idx >= 0) {
            flows.remove(idx);
            tabbedPane.removeTabAt(idx);
        }
    }

    public void closeFlowTab(Flow flow) {
        if (flows.size() <= 1 && !flows.get(0).getStages().isEmpty() && flows.get(0).getStages().get(0).getRawRequest() != null) {
            Flow newFlow = new Flow("Flow 1");
            newFlow.addStage("Stage 1");
            removeFlowTab(flow);
            addFlowTab(newFlow);
            return;
        }
        if (flows.size() <= 1) {
            return;
        }
        removeFlowTab(flow);
    }

    public void renameFlowTab(Flow flow, String newName) {
        int idx = flows.indexOf(flow);
        if (idx >= 0) {
            flow.setName(newName);
            tabbedPane.setTabComponentAt(idx, createTabComponent(flow));
        }
    }

    public Flow getSelectedFlow() {
        int idx = tabbedPane.getSelectedIndex();
        return idx >= 0 && idx < flows.size() ? flows.get(idx) : null;
    }

    public void selectFlow(Flow flow) {
        int idx = flows.indexOf(flow);
        if (idx >= 0) {
            tabbedPane.setSelectedIndex(idx);
        }
    }

    private JPanel createTabComponent(Flow flow) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        panel.setOpaque(false);
        JLabel label = new JLabel(flow.getName());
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
            if (onFlowClosed != null) onFlowClosed.accept(flow);
        });
        panel.add(closeBtn);
        return panel;
    }

    public List<Flow> getFlows() {
        return new ArrayList<>(flows);
    }
}
