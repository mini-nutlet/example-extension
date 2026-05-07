package io.github.mininutlet.model;

public class AttackConfig {
    private int threadCount = 5;
    private int requestDelayMs = 0;
    private int sleepAfterNRequests = 0;
    private int sleepDurationMs = 0;
    private int maxRetries = 3;

    public int getThreadCount() { return threadCount; }
    public void setThreadCount(int threadCount) { this.threadCount = threadCount; }
    public int getRequestDelayMs() { return requestDelayMs; }
    public void setRequestDelayMs(int requestDelayMs) { this.requestDelayMs = requestDelayMs; }
    public int getSleepAfterNRequests() { return sleepAfterNRequests; }
    public void setSleepAfterNRequests(int sleepAfterNRequests) { this.sleepAfterNRequests = sleepAfterNRequests; }
    public int getSleepDurationMs() { return sleepDurationMs; }
    public void setSleepDurationMs(int sleepDurationMs) { this.sleepDurationMs = sleepDurationMs; }
    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
}
