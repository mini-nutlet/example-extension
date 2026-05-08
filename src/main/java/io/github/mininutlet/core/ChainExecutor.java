package io.github.mininutlet.core;

import io.github.mininutlet.model.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ChainExecutor {
    private final Flow flow;
    private final RequestBuilder requestBuilder;
    private final VariableResolver variableResolver;
    private final ResponseExtractor responseExtractor;
    private final EncodingChain encodingChain;
    private final DetectionEngine detectionEngine;

    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final AtomicBoolean stopped = new AtomicBoolean(false);
    private ExecutorService executorService;
    private final List<AttackResult> allResults = new CopyOnWriteArrayList<>();
    private final AtomicInteger completedCount = new AtomicInteger(0);
    private int totalCount = 0;

    private ExecutorListener listener;
    private ExecutorService originalExecutor;

    public ChainExecutor(Flow flow, EncodingChain encodingChain, DetectionEngine detectionEngine) {
        this.flow = flow;
        this.requestBuilder = new RequestBuilder();
        this.variableResolver = new VariableResolver();
        this.responseExtractor = new ResponseExtractor();
        this.encodingChain = encodingChain;
        this.detectionEngine = detectionEngine;
    }

    public void setListener(ExecutorListener listener) {
        this.listener = listener;
    }

    public void execute(HttpRequestSender sender) {
        stopped.set(false);
        paused.set(false);
        allResults.clear();
        completedCount.set(0);
        totalCount = calculateTotal();

        AttackConfig config = flow.getAttackConfig();
        executorService = Executors.newFixedThreadPool(config.getThreadCount());
        originalExecutor = executorService;

        try {
            executeStageChain(0, new ArrayList<>(), config, sender);
        } catch (Exception e) {
            if (listener != null) {
                listener.onError(e.getMessage());
            }
        } finally {
            executorService.shutdown();
            if (listener != null) {
                listener.onComplete();
            }
        }
    }

    public void pause() {
        paused.set(true);
    }

    public void resume() {
        paused.set(false);
        synchronized (paused) {
            paused.notifyAll();
        }
    }

    public void stop() {
        stopped.set(true);
        resume();
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    public void restart(HttpRequestSender sender) {
        stop();
        execute(sender);
    }

    public List<AttackResult> getResults() {
        return new ArrayList<>(allResults);
    }

    private int calculateTotal() {
        if (flow.getStages().isEmpty()) return 0;
        Stage firstStage = flow.getStages().get(0);
        VariableResolver.VariableIteration it = variableResolver.buildIteration(firstStage, null);
        int total = it.totalCombinations();
        for (int i = 1; i < flow.getStages().size(); i++) {
            VariableResolver.VariableIteration sit = variableResolver.buildIteration(flow.getStages().get(i), null);
            total *= sit.totalCombinations();
        }
        return total;
    }

    private void executeStageChain(int stageIndex, List<StageExecutionRecord> previousResults,
                                   AttackConfig config, HttpRequestSender sender) throws Exception {
        if (stopped.get()) return;
        if (stageIndex >= flow.getStages().size()) return;

        Stage stage = flow.getStages().get(stageIndex);
        Map<String, String> poolVariables = previousResults.isEmpty()
                ? new LinkedHashMap<>()
                : previousResults.get(previousResults.size() - 1).extractedVariables;

        VariableResolver.VariableIteration iteration = variableResolver.buildIteration(stage, poolVariables);

        List<StageExecutionRecord> records = new ArrayList<>();
        int requestNum = 0;
        while (iteration.hasNext()) {
            checkPaused();
            if (stopped.get()) return;

            Map<String, String> resolvedVars = iteration.next();
            String request = requestBuilder.build(stage.getRawRequest().toString(), resolvedVars);

            String encodedRequest = request;
            if (!encodingChain.getEncoders().isEmpty()) {
                for (Map.Entry<String, String> entry : resolvedVars.entrySet()) {
                    String encoded = encodingChain.apply(entry.getValue());
                    encodedRequest = encodedRequest.replace(entry.getValue(), encoded);
                }
            }

            int retries = 0;
            boolean success = false;
            String response = null;
            int statusCode = 0;
            long elapsedMs = 0;

            while (retries <= config.getMaxRetries() && !success) {
                if (stopped.get()) return;
                checkPaused();
                AttackResult ar = new AttackResult();
                try {
                    long start = System.currentTimeMillis();
                    String resp = sender.send(encodedRequest);
                    elapsedMs = System.currentTimeMillis() - start;

                    response = resp;
                    statusCode = parseStatusCode(resp);
                    success = true;

                    ar.setRequest(encodedRequest);
                    ar.setResponse(resp);
                    ar.setStatusCode(statusCode);
                    ar.setResponseLength(resp != null ? resp.length() : 0);
                    ar.setElapsedMs(elapsedMs);
                    ar.setFlowId(flow.getId());
                    ar.setFlowName(flow.getName());
                    ar.setStageId(stage.getId());
                    ar.setStageName(stage.getName());
                    ar.setRequestIndex(requestNum);
                    ar.getResolvedVariables().putAll(resolvedVars);
                    ar.setBaselineRequest(stage.getRawRequest().toString());
                    ar.setBaselineResponse(stage.getRawResponse().toString());

                    Map<String, String> extracted = responseExtractor.extract(resp, stage.getExtractionRules(), resp);
                    StageExecutionRecord record = new StageExecutionRecord(stage, resolvedVars, extracted, resp);
                    records.add(record);

                    ar.setDetectionResult(DetectionResult.SAFE);
                    if (stageIndex == flow.getStages().size() - 1) {
                        ar.setDetectionResult(detectionEngine.evaluate(ar));
                    }

                    allResults.add(ar);
                    int done = completedCount.incrementAndGet();
                    if (listener != null) {
                        listener.onProgress(done, totalCount, ar);
                    }
                } catch (Exception e) {
                    retries++;
                    if (retries > config.getMaxRetries()) {
                        ar.setRequest(encodedRequest);
                        ar.setFlowId(flow.getId());
                        ar.setFlowName(flow.getName());
                        ar.setStageId(stage.getId());
                        ar.setStageName(stage.getName());
                        ar.setRequestIndex(requestNum);
                        ar.getResolvedVariables().putAll(resolvedVars);
                        ar.setDetectionResult(DetectionResult.REQUEST_FAILED);
                        ar.setErrorMessage(e.getMessage());
                        allResults.add(ar);
                        int done = completedCount.incrementAndGet();
                        if (listener != null) {
                            listener.onProgress(done, totalCount, ar);
                        }
                    }
                }

                if (config.getRequestDelayMs() > 0 && success) {
                    Thread.sleep(config.getRequestDelayMs());
                }
            }
            requestNum++;

            if (config.getSleepAfterNRequests() > 0 && requestNum > 0
                    && requestNum % config.getSleepAfterNRequests() == 0) {
                Thread.sleep(config.getSleepDurationMs());
            }
        }

        if (stageIndex < flow.getStages().size() - 1 && !stopped.get()) {
            for (StageExecutionRecord record : records) {
                List<StageExecutionRecord> chain = new ArrayList<>(previousResults);
                chain.add(record);
                executeStageChain(stageIndex + 1, chain, config, sender);
            }
        }
    }

    private void checkPaused() {
        while (paused.get()) {
            synchronized (paused) {
                try {
                    paused.wait(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private int parseStatusCode(String response) {
        if (response == null || response.isEmpty()) return 0;
        String[] lines = response.split("\\r?\\n");
        if (lines.length > 0) {
            String[] parts = lines[0].split("\\s+");
            if (parts.length >= 2) {
                try {
                    return Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    // ignore
                }
            }
        }
        return 0;
    }

    private static class StageExecutionRecord {
        final Stage stage;
        final Map<String, String> resolvedVars;
        final Map<String, String> extractedVariables;
        final String response;

        StageExecutionRecord(Stage stage, Map<String, String> resolvedVars,
                             Map<String, String> extractedVars, String response) {
            this.stage = stage;
            this.resolvedVars = resolvedVars;
            this.extractedVariables = extractedVars;
            this.response = response;
        }
    }

    public interface HttpRequestSender {
        String send(String request) throws Exception;
    }

    public interface ExecutorListener {
        void onProgress(int completed, int total, AttackResult lastResult);
        void onComplete();
        void onError(String message);
    }
}
