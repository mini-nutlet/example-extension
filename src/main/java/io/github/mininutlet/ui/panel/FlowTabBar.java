package io.github.mininutlet.ui.panel;

import io.github.mininutlet.model.Flow;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.ActionEvent;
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
            if (idx >= 0 && idx < flows.size() && onFlowSelected != null) {
                onFlowSelected.accept(flows.get(idx));
            }
        });
        add(tabbedPane, BorderLayout.CENTER);
        addAddButton();
    }

    private void addAddButton() {
        JButton addBtn = new JButton("+");
        addBtn.setPreferredSize(new Dimension(30, 24));
        addBtn.setToolTipText("Add new Flow");
        addBtn.addActionListener(e -> {
            if (onFlowAdded != null) onFlowAdded.run();
        });
        add(addBtn, BorderLayout.EAST);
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
        tabbedPane.addTab(flow.getName(), null);
        int idx = tabbedPane.getTabCount() - 1;
        tabbedPane.setTabComponentAt(idx, createTabComponent(flow, idx));
        tabbedPane.setSelectedIndex(idx);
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
            tabbedPane.setTabComponentAt(idx, createTabComponent(flow, idx));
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

    private JPanel createTabComponent(Flow flow, int index) {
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
