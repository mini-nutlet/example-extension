package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class BurpStyleButton extends JButton {
    private static final Dimension DEFAULT_SIZE = new Dimension(100, 28);

    public BurpStyleButton(String text) {
        super(text);
        setPreferredSize(DEFAULT_SIZE);
        setMinimumSize(DEFAULT_SIZE);
        setMaximumSize(DEFAULT_SIZE);
        setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static void equalizeWidth(JButton... buttons) {
        int maxWidth = 0;
        for (JButton b : buttons) {
            maxWidth = Math.max(maxWidth, b.getPreferredSize().width);
        }
        Dimension size = new Dimension(maxWidth, DEFAULT_SIZE.height);
        for (JButton b : buttons) {
            b.setPreferredSize(size);
            b.setMinimumSize(size);
            b.setMaximumSize(size);
        }
    }
}
