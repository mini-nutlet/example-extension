package io.github.mininutlet.ui.panel;

import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;

import javax.swing.*;
import java.awt.*;

public class RequestResponsePanel extends JPanel {

    private final HttpRequestEditor requestEditor;
    private final HttpResponseEditor responseEditor;

    public RequestResponsePanel(HttpRequestEditor requestEditor, HttpResponseEditor responseEditor) {
        this.requestEditor = requestEditor;
        this.responseEditor = responseEditor;
        setLayout(new BorderLayout());
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.addTab("Request", requestEditor.uiComponent());
        tabbedPane.addTab("Response", responseEditor.uiComponent());
        add(tabbedPane, BorderLayout.CENTER);
    }

    public HttpRequest getRequest() {
        return requestEditor.getRequest();
    }

    public void setRequest(HttpRequest request) {
        requestEditor.setRequest(request);
    }

    public void setResponse(HttpResponse response) {
        if (response != null) {
            responseEditor.setResponse(response);
        }
    }

    public void clearRequest() { requestEditor.setRequest(null); }
    public void clearResponse() { responseEditor.setResponse(null); }
}
