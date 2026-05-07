package io.github.mininutlet.core;

import java.util.Map;

public class RequestBuilder {

    public String build(String template, Map<String, String> variables) {
        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("<<" + entry.getKey() + ">>", entry.getValue());
        }
        return result;
    }

    public static String stripVariableMarkers(String template) {
        if (template == null) return "";
        return template.replaceAll("<<\\w+>>", "");
    }
}
