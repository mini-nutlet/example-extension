package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class SectionSeparator extends JPanel {

    public SectionSeparator(String title) {
        setLayout(new BorderLayout());
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12));
        label.setForeground(UIManager.getColor("Label.foreground"));
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);

        JPanel linePanel = new JPanel(new BorderLayout());
        linePanel.add(separator, BorderLayout.CENTER);

        add(label, BorderLayout.WEST);
        add(linePanel, BorderLayout.CENTER);
    }
}
