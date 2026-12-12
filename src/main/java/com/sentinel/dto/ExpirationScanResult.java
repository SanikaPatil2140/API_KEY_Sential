package com.sentinel.dto;

import java.time.LocalDateTime;

public class ExpirationScanResult {

    private LocalDateTime executionTime;
    private int totalKeysScanned;
    private int statusUpdatedCount;
    private int activeCount;
    private int expiringSoonCount;
    private int warningCount;
    private int criticalCount;
    private int expiredCount;
    private String message;

    public ExpirationScanResult() {
        this.executionTime = LocalDateTime.now();
    }

    public ExpirationScanResult(int totalKeysScanned, int statusUpdatedCount,
                                int activeCount, int expiringSoonCount, int warningCount,
                                int criticalCount, int expiredCount, String message) {
        this.executionTime = LocalDateTime.now();
        this.totalKeysScanned = totalKeysScanned;
        this.statusUpdatedCount = statusUpdatedCount;
        this.activeCount = activeCount;
        this.expiringSoonCount = expiringSoonCount;
        this.warningCount = warningCount;
        this.criticalCount = criticalCount;
        this.expiredCount = expiredCount;
        this.message = message;
    }

    public LocalDateTime getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(LocalDateTime executionTime) {
        this.executionTime = executionTime;
    }

    public int getTotalKeysScanned() {
        return totalKeysScanned;
    }

    public void setTotalKeysScanned(int totalKeysScanned) {
        this.totalKeysScanned = totalKeysScanned;
    }

    public int getStatusUpdatedCount() {
        return statusUpdatedCount;
    }

    public void setStatusUpdatedCount(int statusUpdatedCount) {
        this.statusUpdatedCount = statusUpdatedCount;
    }

    public int getActiveCount() {
        return activeCount;
    }

    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    public int getExpiringSoonCount() {
        return expiringSoonCount;
    }

    public void setExpiringSoonCount(int expiringSoonCount) {
        this.expiringSoonCount = expiringSoonCount;
    }

    public int getWarningCount() {
        return warningCount;
    }

    public void setWarningCount(int warningCount) {
        this.warningCount = warningCount;
    }

    public int getCriticalCount() {
        return criticalCount;
    }

    public void setCriticalCount(int criticalCount) {
        this.criticalCount = criticalCount;
    }

    public int getExpiredCount() {
        return expiredCount;
    }

    public void setExpiredCount(int expiredCount) {
        this.expiredCount = expiredCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

