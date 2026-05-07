package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class SectionSeparator extends JPanel {

    public SectionSeparator(String title, String description) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        add(separator);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(descLabel.getFont().deriveFont(Font.PLAIN, descLabel.getFont().getSize() * 0.85f));
        descLabel.setForeground(UIManager.getColor("Label.disabledForeground"));
        descLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.SOUTH);
        add(textPanel);
    }
}
