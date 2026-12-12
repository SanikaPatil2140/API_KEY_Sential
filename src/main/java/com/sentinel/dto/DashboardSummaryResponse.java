package com.sentinel.dto;

import java.util.List;
import java.util.Map;

public class DashboardSummaryResponse {

    private long totalKeys;
    private long activeKeys;
    private long expiringSoonKeys;
    private long warningKeys;
    private long criticalKeys;
    private long expiredKeys;

    private List<ApiKeyResponse> upcomingExpiringKeys;
    private Map<String, Long> providerDistribution;
    private Map<String, Long> environmentDistribution;
    private List<NotificationHistoryResponse> recentNotifications;

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(long totalKeys, long activeKeys, long expiringSoonKeys,
                                    long warningKeys, long criticalKeys, long expiredKeys,
                                    List<ApiKeyResponse> upcomingExpiringKeys,
                                    Map<String, Long> providerDistribution,
                                    Map<String, Long> environmentDistribution,
                                    List<NotificationHistoryResponse> recentNotifications) {
        this.totalKeys = totalKeys;
        this.activeKeys = activeKeys;
        this.expiringSoonKeys = expiringSoonKeys;
        this.warningKeys = warningKeys;
        this.criticalKeys = criticalKeys;
        this.expiredKeys = expiredKeys;
        this.upcomingExpiringKeys = upcomingExpiringKeys;
        this.providerDistribution = providerDistribution;
        this.environmentDistribution = environmentDistribution;
        this.recentNotifications = recentNotifications;
    }

    public long getTotalKeys() {
        return totalKeys;
    }

    public void setTotalKeys(long totalKeys) {
        this.totalKeys = totalKeys;
    }

    public long getActiveKeys() {
        return activeKeys;
    }

    public void setActiveKeys(long activeKeys) {
        this.activeKeys = activeKeys;
    }

    public long getExpiringSoonKeys() {
        return expiringSoonKeys;
    }

    public void setExpiringSoonKeys(long expiringSoonKeys) {
        this.expiringSoonKeys = expiringSoonKeys;
    }

    public long getWarningKeys() {
        return warningKeys;
    }

    public void setWarningKeys(long warningKeys) {
        this.warningKeys = warningKeys;
    }

    public long getCriticalKeys() {
        return criticalKeys;
    }

    public void setCriticalKeys(long criticalKeys) {
        this.criticalKeys = criticalKeys;
    }

    public long getExpiredKeys() {
        return expiredKeys;
    }

    public void setExpiredKeys(long expiredKeys) {
        this.expiredKeys = expiredKeys;
    }

    public List<ApiKeyResponse> getUpcomingExpiringKeys() {
        return upcomingExpiringKeys;
    }

    public void setUpcomingExpiringKeys(List<ApiKeyResponse> upcomingExpiringKeys) {
        this.upcomingExpiringKeys = upcomingExpiringKeys;
    }

    public Map<String, Long> getProviderDistribution() {
        return providerDistribution;
    }

    public void setProviderDistribution(Map<String, Long> providerDistribution) {
        this.providerDistribution = providerDistribution;
    }

    public Map<String, Long> getEnvironmentDistribution() {
        return environmentDistribution;
    }

    public void setEnvironmentDistribution(Map<String, Long> environmentDistribution) {
        this.environmentDistribution = environmentDistribution;
    }

    public List<NotificationHistoryResponse> getRecentNotifications() {
        return recentNotifications;
    }

    public void setRecentNotifications(List<NotificationHistoryResponse> recentNotifications) {
        this.recentNotifications = recentNotifications;
    }
}

