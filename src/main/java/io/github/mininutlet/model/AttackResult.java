package io.github.mininutlet.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AttackResult {
    private final String id;
    private int requestIndex;
    private String flowId;
    private String flowName;
    private String stageId;
    private String stageName;
    private Map<String, String> resolvedVariables = new LinkedHashMap<>();
    private String request;
    private String response;
    private int statusCode;
    private long responseLength;
    private long elapsedMs;
    private DetectionResult detectionResult = DetectionResult.SAFE;
    private String errorMessage;
    private String baselineRequest;
    private String baselineResponse;
    private int baselineStatusCode;
    private List<StageResult> stageResults = new ArrayList<>();

    public AttackResult() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() { return id; }
    public int getRequestIndex() { return requestIndex; }
    public void setRequestIndex(int requestIndex) { this.requestIndex = requestIndex; }
    public String getFlowId() { return flowId; }
    public void setFlowId(String flowId) { this.flowId = flowId; }
    public String getFlowName() { return flowName; }
    public void setFlowName(String flowName) { this.flowName = flowName; }
    public String getStageId() { return stageId; }
    public void setStageId(String stageId) { this.stageId = stageId; }
    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }
    public Map<String, String> getResolvedVariables() { return resolvedVariables; }
    public String getRequest() { return request; }
    public void setRequest(String request) { this.request = request; }
    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    public long getResponseLength() { return responseLength; }
    public void setResponseLength(long responseLength) { this.responseLength = responseLength; }
    public long getElapsedMs() { return elapsedMs; }
    public void setElapsedMs(long elapsedMs) { this.elapsedMs = elapsedMs; }
    public DetectionResult getDetectionResult() { return detectionResult; }
    public void setDetectionResult(DetectionResult detectionResult) { this.detectionResult = detectionResult; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getBaselineRequest() { return baselineRequest; }
    public void setBaselineRequest(String baselineRequest) { this.baselineRequest = baselineRequest; }
    public String getBaselineResponse() { return baselineResponse; }
    public void setBaselineResponse(String baselineResponse) { this.baselineResponse = baselineResponse; }
    public int getBaselineStatusCode() { return baselineStatusCode; }
    public void setBaselineStatusCode(int baselineStatusCode) { this.baselineStatusCode = baselineStatusCode; }
    public List<StageResult> getStageResults() { return stageResults; }

    public static class StageResult {
        private String stageId;
        private String stageName;
        private String request;
        private String response;
        private String originalRequest;
        private String originalResponse;
        private int statusCode;
        private long responseLength;
        private long elapsedMs;

        public String getStageId() { return stageId; }
        public void setStageId(String stageId) { this.stageId = stageId; }
        public String getStageName() { return stageName; }
        public void setStageName(String stageName) { this.stageName = stageName; }
        public String getRequest() { return request; }
        public void setRequest(String request) { this.request = request; }
        public String getResponse() { return response; }
        public void setResponse(String response) { this.response = response; }
        public String getOriginalRequest() { return originalRequest; }
        public void setOriginalRequest(String originalRequest) { this.originalRequest = originalRequest; }
        public String getOriginalResponse() { return originalResponse; }
        public void setOriginalResponse(String originalResponse) { this.originalResponse = originalResponse; }
        public int getStatusCode() { return statusCode; }
        public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
        public long getResponseLength() { return responseLength; }
        public void setResponseLength(long responseLength) { this.responseLength = responseLength; }
        public long getElapsedMs() { return elapsedMs; }
        public void setElapsedMs(long elapsedMs) { this.elapsedMs = elapsedMs; }
    }
}
