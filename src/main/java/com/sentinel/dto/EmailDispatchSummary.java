package com.sentinel.dto;

public class EmailDispatchSummary {

    private int totalEvaluated;
    private int emailsSent;
    private int skippedPreferences;
    private int skippedDuplicates;
    private int failures;

    public EmailDispatchSummary() {
    }

    public EmailDispatchSummary(int totalEvaluated, int emailsSent, int skippedPreferences, int skippedDuplicates, int failures) {
        this.totalEvaluated = totalEvaluated;
        this.emailsSent = emailsSent;
        this.skippedPreferences = skippedPreferences;
        this.skippedDuplicates = skippedDuplicates;
        this.failures = failures;
    }

    public int getTotalEvaluated() {
        return totalEvaluated;
    }

    public void setTotalEvaluated(int totalEvaluated) {
        this.totalEvaluated = totalEvaluated;
    }

    public int getEmailsSent() {
        return emailsSent;
    }

    public void setEmailsSent(int emailsSent) {
        this.emailsSent = emailsSent;
    }

    public int getSkippedPreferences() {
        return skippedPreferences;
    }

    public void setSkippedPreferences(int skippedPreferences) {
        this.skippedPreferences = skippedPreferences;
    }

    public int getSkippedDuplicates() {
        return skippedDuplicates;
    }

    public void setSkippedDuplicates(int skippedDuplicates) {
        this.skippedDuplicates = skippedDuplicates;
    }

    public int getFailures() {
        return failures;
    }

    public void setFailures(int failures) {
        this.failures = failures;
    }
}

