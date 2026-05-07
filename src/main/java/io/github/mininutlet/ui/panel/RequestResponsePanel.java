package io.github.mininutlet.ui.panel;

import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;

import javax.swing.*;
import java.awt.*;

public class RequestResponsePanel extends JPanel {

    private final JTabbedPane tabbedPane;
    private final HttpRequestEditor requestEditor;
    private final HttpResponseEditor responseEditor;

    public RequestResponsePanel(HttpRequestEditor requestEditor, HttpResponseEditor responseEditor) {
        this.requestEditor = requestEditor;
        this.responseEditor = responseEditor;
        setLayout(new BorderLayout());
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);

        tabbedPane.addTab("Requests", requestEditor.uiComponent());
        tabbedPane.addTab("Response", responseEditor.uiComponent());

        add(tabbedPane, BorderLayout.CENTER);
    }

    public String getRequestText() {
        HttpRequest req = requestEditor.getRequest();
        return req != null ? req.toString() : "";
    }

    public void setRequestText(String text) {
        if (text != null && !text.isEmpty()) {
            requestEditor.setRequest(HttpRequest.httpRequest(ByteArray.byteArray(text.getBytes())));
        }
    }

    public void setResponseText(String text) {
        if (text != null && !text.isEmpty()) {
            responseEditor.setResponse(HttpResponse.httpResponse(ByteArray.byteArray(text.getBytes())));
            tabbedPane.setSelectedIndex(1);
        }
    }

    public void clearRequest() {
        requestEditor.setRequest(null);
    }

    public void clearResponse() {
        responseEditor.setResponse(null);
    }

    public void showRequestTab() {
        tabbedPane.setSelectedIndex(0);
    }

    public void showResponseTab() {
        tabbedPane.setSelectedIndex(1);
    }
}
