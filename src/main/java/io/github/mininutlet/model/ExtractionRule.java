package io.github.mininutlet.model;

import java.util.UUID;

public class ExtractionRule {
    private final String id;
    private String variableName;
    private ExtractType type;
    private String expression;
    private String stageName;

    public ExtractionRule(String variableName, ExtractType type, String expression, String stageName) {
        this.id = UUID.randomUUID().toString();
        this.variableName = variableName;
        this.type = type;
        this.expression = expression;
        this.stageName = stageName;
    }

    public String getId() { return id; }
    public String getVariableName() { return variableName; }
    public void setVariableName(String variableName) { this.variableName = variableName; }
    public ExtractType getType() { return type; }
    public void setType(ExtractType type) { this.type = type; }
    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }
    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }
}
