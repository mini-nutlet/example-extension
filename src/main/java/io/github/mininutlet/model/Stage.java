package io.github.mininutlet.model;

import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Stage {
    private final String id;
    private String name;
    private int order;
    private HttpRequest rawRequest;
    private HttpResponse rawResponse;
    private List<Variable> variables = new ArrayList<>();
    private List<ExtractionRule> extractionRules = new ArrayList<>();

    public Stage(String name, int order) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.order = order;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }
    public HttpRequest getRawRequest() { return rawRequest; }
    public void setRawRequest(HttpRequest rawRequest) { this.rawRequest = rawRequest; }
    public HttpResponse getRawResponse() { return rawResponse; }
    public void setRawResponse(HttpResponse rawResponse) { this.rawResponse = rawResponse; }
    public List<Variable> getVariables() { return variables; }
    public List<ExtractionRule> getExtractionRules() { return extractionRules; }

    public boolean allVariablesFilled() {
        return variables.stream().allMatch(Variable::isFilled);
    }

    public boolean hasRequest() {
        return rawRequest != null;
    }

    public boolean hasResponse() {
        return rawResponse != null;
    }
}
