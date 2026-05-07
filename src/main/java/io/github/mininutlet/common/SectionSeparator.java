package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class SectionSeparator extends JPanel {

    public SectionSeparator(String title, String description) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        add(separator);
        add(Box.createVerticalStrut(6));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel descLabel = new JLabel(description);
        descLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel textPanel = new JPanel(new BorderLayout(0, 6));
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.SOUTH);
        add(textPanel);
    }
}
