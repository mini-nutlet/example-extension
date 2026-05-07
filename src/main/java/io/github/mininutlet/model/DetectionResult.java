package io.github.mininutlet.model;

public enum DetectionResult {
    CONFIRMED_INJECTION("Confirmed Injection"),
    SUSPECTED_INJECTION("Suspected Injection"),
    REQUEST_FAILED("Request Failed"),
    SAFE("Safe");

    private final String label;

    DetectionResult(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
