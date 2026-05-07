package io.github.mininutlet.ui.panel;

import javax.swing.*;
import java.awt.*;

public class RequestResponsePanel extends JPanel {

    private final JTabbedPane tabbedPane;
    private final JTextArea requestArea;
    private final JTextArea responseArea;

    public RequestResponsePanel() {
        setLayout(new BorderLayout());
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);

        requestArea = new JTextArea();
        requestArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        requestArea.setEditable(true);
        requestArea.setTabSize(4);

        responseArea = new JTextArea();
        responseArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        responseArea.setEditable(false);
        responseArea.setTabSize(4);

        tabbedPane.addTab("Requests", new JScrollPane(requestArea));
        tabbedPane.addTab("Response", new JScrollPane(responseArea));

        add(tabbedPane, BorderLayout.CENTER);
    }

    public String getRequestText() {
        return requestArea.getText();
    }

    public void setRequestText(String text) {
        requestArea.setText(text != null ? text : "");
    }

    public String getResponseText() {
        return responseArea.getText();
    }

    public void setResponseText(String text) {
        responseArea.setText(text != null ? text : "");
        tabbedPane.setSelectedIndex(1);
    }

    public void showRequestTab() {
        tabbedPane.setSelectedIndex(0);
    }

    public void showResponseTab() {
        tabbedPane.setSelectedIndex(1);
    }
}
