package com.sentinel.dto;

import java.util.List;

public class OrganizationDashboardResponse {

    private Long organizationId;
    private String organizationName;
    private String description;
    private String currentUserRole;
    private long totalKeys;
    private long activeKeys;
    private long expiringSoonKeys;
    private long warningKeys;
    private long criticalKeys;
    private long expiredKeys;
    private List<ApiKeyResponse> keys;
    private List<OrgMemberResponse> members;

    public OrganizationDashboardResponse() {
    }

    public OrganizationDashboardResponse(Long organizationId, String organizationName, String description,
                                         String currentUserRole, long totalKeys, long activeKeys,
                                         long expiringSoonKeys, long warningKeys, long criticalKeys,
                                         long expiredKeys, List<ApiKeyResponse> keys, List<OrgMemberResponse> members) {
        this.organizationId = organizationId;
        this.organizationName = organizationName;
        this.description = description;
        this.currentUserRole = currentUserRole;
        this.totalKeys = totalKeys;
        this.activeKeys = activeKeys;
        this.expiringSoonKeys = expiringSoonKeys;
        this.warningKeys = warningKeys;
        this.criticalKeys = criticalKeys;
        this.expiredKeys = expiredKeys;
        this.keys = keys;
        this.members = members;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCurrentUserRole() {
        return currentUserRole;
    }

    public void setCurrentUserRole(String currentUserRole) {
        this.currentUserRole = currentUserRole;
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

    public List<ApiKeyResponse> getKeys() {
        return keys;
    }

    public void setKeys(List<ApiKeyResponse> keys) {
        this.keys = keys;
    }

    public List<OrgMemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<OrgMemberResponse> members) {
        this.members = members;
    }
}

