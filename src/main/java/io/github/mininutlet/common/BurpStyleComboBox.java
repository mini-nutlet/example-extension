package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class BurpStyleComboBox<T> extends JComboBox<T> {
    private static final Dimension DEFAULT_SIZE = new Dimension(150, 24);

    public BurpStyleComboBox() {
        setPreferredSize(DEFAULT_SIZE);
        setMinimumSize(new Dimension(80, 24));
    }

    public static void equalizeWidth(JComboBox<?>... boxes) {
        int maxWidth = 0;
        for (JComboBox<?> b : boxes) {
            maxWidth = Math.max(maxWidth, b.getPreferredSize().width);
        }
        Dimension size = new Dimension(maxWidth, boxes[0].getPreferredSize().height);
        for (JComboBox<?> b : boxes) {
            b.setPreferredSize(size);
            b.setMinimumSize(size);
        }
    }
}
