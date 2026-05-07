package io.github.mininutlet.ui.panel;

import io.github.mininutlet.core.EncodingChain;
import io.github.mininutlet.encoders.Base64Encoder;
import io.github.mininutlet.encoders.GzipEncoder;
import io.github.mininutlet.encoders.PayloadEncoder;
import io.github.mininutlet.encoders.UrlEncoder;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EncoderChainPanel extends JPanel {

    private final JTable table;
    private final EncoderTableModel model;
    private final EncodingChain encodingChain;
    private final List<PayloadEncoder> availableEncoders;
    private static final Dimension BTN_SIZE = new Dimension(110, 26);

    public EncoderChainPanel(EncodingChain encodingChain) {
        this.encodingChain = encodingChain;
        this.availableEncoders = new ArrayList<>();
        availableEncoders.add(new UrlEncoder());
        availableEncoders.add(new Base64Encoder());
        availableEncoders.add(new GzipEncoder());

        setLayout(new BorderLayout(5, 0));

        model = new EncoderTableModel();
        table = new JTable(model);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMinWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(200, 150));
        add(scrollPane, BorderLayout.CENTER);

        JPanel leftBtnPanel = new JPanel();
        leftBtnPanel.setLayout(new BoxLayout(leftBtnPanel, BoxLayout.Y_AXIS));
        leftBtnPanel.setPreferredSize(new Dimension(120, 80));

        JButton addBtn = new JButton("Add");
        addBtn.setPreferredSize(BTN_SIZE); addBtn.setMinimumSize(BTN_SIZE); addBtn.setMaximumSize(BTN_SIZE);
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.addActionListener(e -> showEncoderSelector());
        leftBtnPanel.add(addBtn);
        leftBtnPanel.add(Box.createVerticalStrut(3));

        JButton removeBtn = new JButton("Remove");
        removeBtn.setPreferredSize(BTN_SIZE); removeBtn.setMinimumSize(BTN_SIZE); removeBtn.setMaximumSize(BTN_SIZE);
        removeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                encodingChain.getEncoders().remove(row);
                model.fireTableDataChanged();
            }
        });
        leftBtnPanel.add(removeBtn);
        leftBtnPanel.add(Box.createVerticalStrut(3));

        JButton clearBtn = new JButton("Clear");
        clearBtn.setPreferredSize(BTN_SIZE); clearBtn.setMinimumSize(BTN_SIZE); clearBtn.setMaximumSize(BTN_SIZE);
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearBtn.addActionListener(e -> {
            encodingChain.clear();
            model.fireTableDataChanged();
        });
        leftBtnPanel.add(clearBtn);

        add(leftBtnPanel, BorderLayout.WEST);
    }

    private void showEncoderSelector() {
        String[] names = availableEncoders.stream().map(PayloadEncoder::name).toArray(String[]::new);
        String selected = (String) JOptionPane.showInputDialog(this,
                "Select Encoder", "Add Encoder",
                JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
        if (selected != null) {
            for (PayloadEncoder e : availableEncoders) {
                if (e.name().equals(selected)) {
                    encodingChain.addEncoder(e);
                    model.fireTableDataChanged();
                    break;
                }
            }
        }
    }

    public void refreshList() {
        model.fireTableDataChanged();
    }

    private class EncoderTableModel extends AbstractTableModel {
        private final String[] columns = {"Order", "Encoder"};

        @Override public int getRowCount() { return encodingChain.getEncoders().size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public Object getValueAt(int row, int col) {
            PayloadEncoder e = encodingChain.getEncoders().get(row);
            switch (col) {
                case 0: return row + 1;
                case 1: return e.name();
                default: return "";
            }
        }
    }
}
