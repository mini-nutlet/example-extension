package io.github.mininutlet.common;

import javax.swing.*;
import java.awt.*;

public class BurpStyleTextField extends JTextField {
    private static final Dimension DEFAULT_SIZE = new Dimension(150, 24);

    public BurpStyleTextField() {
        this(15);
    }

    public BurpStyleTextField(int columns) {
        super(columns);
        setPreferredSize(DEFAULT_SIZE);
        setMinimumSize(new Dimension(80, 24));
    }

    public static void equalizeWidth(JTextField... fields) {
        int maxWidth = 0;
        for (JTextField f : fields) {
            maxWidth = Math.max(maxWidth, f.getPreferredSize().width);
        }
        Dimension size = new Dimension(maxWidth, fields[0].getPreferredSize().height);
        for (JTextField f : fields) {
            f.setPreferredSize(size);
            f.setMinimumSize(size);
        }
    }
}
