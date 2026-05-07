package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class BurpStyleLabel extends JLabel {
    private static final Dimension DEFAULT_SIZE = new Dimension(100, 24);

    public BurpStyleLabel(String text) {
        super(text);
        setHorizontalAlignment(SwingConstants.LEFT);
        setPreferredSize(DEFAULT_SIZE);
    }

    public BurpStyleLabel(String text, int width) {
        super(text);
        setHorizontalAlignment(SwingConstants.LEFT);
        Dimension size = new Dimension(width, 24);
        setPreferredSize(size);
        setMinimumSize(size);
    }

    public static void equalizeWidth(JLabel... labels) {
        int maxWidth = 0;
        for (JLabel l : labels) {
            maxWidth = Math.max(maxWidth, l.getPreferredSize().width);
        }
        for (JLabel l : labels) {
            Dimension size = new Dimension(maxWidth, l.getPreferredSize().height);
            l.setPreferredSize(size);
            l.setMinimumSize(size);
        }
    }
}
