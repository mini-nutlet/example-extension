package io.github.mininutlet.model;

import java.util.UUID;

public class Variable {
    private final String id;
    private String name;
    private VariableType type;
    private String fixedValue;
    private String payloadPath;
    private String poolRef;
    private boolean filled;

    public Variable(String name, VariableType type) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.type = type;
        this.filled = false;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public VariableType getType() { return type; }
    public void setType(VariableType type) { this.type = type; }
    public String getFixedValue() { return fixedValue; }
    public void setFixedValue(String fixedValue) { this.fixedValue = fixedValue; }
    public String getPayloadPath() { return payloadPath; }
    public void setPayloadPath(String payloadPath) { this.payloadPath = payloadPath; }
    public String getPoolRef() { return poolRef; }
    public void setPoolRef(String poolRef) { this.poolRef = poolRef; }
    public boolean isFilled() { return filled; }
    public void setFilled(boolean filled) { this.filled = filled; }

    public boolean validate() {
        switch (type) {
            case FIXED:
                return fixedValue != null && !fixedValue.isEmpty();
            case WORDLIST:
                return payloadPath != null && !payloadPath.isEmpty();
            case VARIABLE_POOL:
                return poolRef != null && !poolRef.isEmpty();
            default:
                return false;
        }
    }
}
