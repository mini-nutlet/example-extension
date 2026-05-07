package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class SectionSeparator extends JPanel {

    public SectionSeparator(String title) {
        setLayout(new BorderLayout());
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        JLabel label = new JLabel(" " + title + " ");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11));
        label.setForeground(UIManager.getColor("Label.disabledForeground"));
        add(separator, BorderLayout.CENTER);
        add(label, BorderLayout.WEST);
    }
}
