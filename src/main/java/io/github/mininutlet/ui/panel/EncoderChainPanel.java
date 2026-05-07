package io.github.mininutlet.ui.panel;

import io.github.mininutlet.common.BurpStyleButton;
import io.github.mininutlet.core.EncodingChain;
import io.github.mininutlet.encoders.Base64Encoder;
import io.github.mininutlet.encoders.GzipEncoder;
import io.github.mininutlet.encoders.PayloadEncoder;
import io.github.mininutlet.encoders.UrlEncoder;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EncoderChainPanel extends JPanel {

    private final DefaultListModel<String> listModel;
    private final JList<String> encoderList;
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

        listModel = new DefaultListModel<>();
        encoderList = new JList<>(listModel);
        encoderList.setFont(new Font("Dialog", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(encoderList);
        scrollPane.setPreferredSize(new Dimension(200, 60));
        add(scrollPane, BorderLayout.CENTER);

        JPanel leftBtnPanel = new JPanel();
        leftBtnPanel.setLayout(new BoxLayout(leftBtnPanel, BoxLayout.Y_AXIS));
        leftBtnPanel.setPreferredSize(new Dimension(120, 80));

        BurpStyleButton addBtn = new BurpStyleButton("Add Encoder");
        addBtn.setPreferredSize(BTN_SIZE);
        addBtn.setMinimumSize(BTN_SIZE);
        addBtn.setMaximumSize(BTN_SIZE);
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.addActionListener(e -> showEncoderSelector());
        leftBtnPanel.add(addBtn);
        leftBtnPanel.add(Box.createVerticalStrut(3));

        BurpStyleButton removeBtn = new BurpStyleButton("Remove");
        removeBtn.setPreferredSize(BTN_SIZE);
        removeBtn.setMinimumSize(BTN_SIZE);
        removeBtn.setMaximumSize(BTN_SIZE);
        removeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        removeBtn.addActionListener(e -> {
            int idx = encoderList.getSelectedIndex();
            if (idx >= 0) {
                encodingChain.getEncoders().remove(idx);
                listModel.remove(idx);
            }
        });
        leftBtnPanel.add(removeBtn);
        leftBtnPanel.add(Box.createVerticalStrut(3));

        BurpStyleButton clearBtn = new BurpStyleButton("Clear");
        clearBtn.setPreferredSize(BTN_SIZE);
        clearBtn.setMinimumSize(BTN_SIZE);
        clearBtn.setMaximumSize(BTN_SIZE);
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearBtn.addActionListener(e -> {
            encodingChain.clear();
            listModel.clear();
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
                    listModel.addElement(e.name());
                    break;
                }
            }
        }
    }

    public void refreshList() {
        listModel.clear();
        for (PayloadEncoder e : encodingChain.getEncoders()) {
            listModel.addElement(e.name());
        }
    }
}
