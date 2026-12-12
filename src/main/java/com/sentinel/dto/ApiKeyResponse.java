package com.sentinel.dto;

import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ApiKeyResponse {

    private Long id;
    private String apiName;
    private String providerName;
    private String maskedKey;
    private Environment environment;
    private LocalDate creationDate;
    private LocalDate expirationDate;
    private String description;
    private KeyStatus status;
    private long daysRemaining;
    private String statusBadgeClass;
    private Long organizationId;
    private String organizationName;
    private Long userId;
    private String ownerUsername;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ApiKeyResponse() {
    }

    public ApiKeyResponse(Long id, String apiName, String providerName, String maskedKey,
                          Environment environment, LocalDate creationDate, LocalDate expirationDate,
                          String description, KeyStatus status, long daysRemaining, String statusBadgeClass,
                          Long organizationId, String organizationName, Long userId, String ownerUsername,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.apiName = apiName;
        this.providerName = providerName;
        this.maskedKey = maskedKey;
        this.environment = environment;
        this.creationDate = creationDate;
        this.expirationDate = expirationDate;
        this.description = description;
        this.status = status;
        this.daysRemaining = daysRemaining;
        this.statusBadgeClass = statusBadgeClass;
        this.organizationId = organizationId;
        this.organizationName = organizationName;
        this.userId = userId;
        this.ownerUsername = ownerUsername;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getMaskedKey() {
        return maskedKey;
    }

    public void setMaskedKey(String maskedKey) {
        this.maskedKey = maskedKey;
    }

    public Environment getEnvironment() {
        return environment;
    }

    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public KeyStatus getStatus() {
        return status;
    }

    public void setStatus(KeyStatus status) {
        this.status = status;
    }

    public long getDaysRemaining() {
        return daysRemaining;
    }

    public void setDaysRemaining(long daysRemaining) {
        this.daysRemaining = daysRemaining;
    }

    public String getStatusBadgeClass() {
        return statusBadgeClass;
    }

    public void setStatusBadgeClass(String statusBadgeClass) {
        this.statusBadgeClass = statusBadgeClass;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

