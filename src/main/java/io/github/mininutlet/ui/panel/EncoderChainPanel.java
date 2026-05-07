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

    public EncoderChainPanel(EncodingChain encodingChain) {
        this.encodingChain = encodingChain;
        this.availableEncoders = new ArrayList<>();
        availableEncoders.add(new UrlEncoder());
        availableEncoders.add(new Base64Encoder());
        availableEncoders.add(new GzipEncoder());

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Encoder Chain"));

        listModel = new DefaultListModel<>();
        encoderList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(encoderList);
        scrollPane.setPreferredSize(new Dimension(200, 60));
        add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 2));
        BurpStyleButton addBtn = new BurpStyleButton("+ Encoder");
        addBtn.setPreferredSize(new Dimension(90, 24));
        addBtn.addActionListener(e -> showEncoderSelector());

        BurpStyleButton removeBtn = new BurpStyleButton("- Remove");
        removeBtn.setPreferredSize(new Dimension(90, 24));
        removeBtn.addActionListener(e -> {
            int idx = encoderList.getSelectedIndex();
            if (idx >= 0) {
                encodingChain.getEncoders().remove(idx);
                listModel.remove(idx);
            }
        });

        BurpStyleButton clearBtn = new BurpStyleButton("Clear");
        clearBtn.setPreferredSize(new Dimension(70, 24));
        clearBtn.addActionListener(e -> {
            encodingChain.clear();
            listModel.clear();
        });

        btnPanel.add(addBtn);
        btnPanel.add(removeBtn);
        btnPanel.add(clearBtn);
        add(btnPanel, BorderLayout.SOUTH);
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
