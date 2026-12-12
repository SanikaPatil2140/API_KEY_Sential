package com.sentinel.dto;

import com.sentinel.entity.enums.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ApiKeyRequest {

    @NotBlank(message = "API name is required")
    @Size(max = 100, message = "API name cannot exceed 100 characters")
    private String apiName;

    @NotBlank(message = "Provider name is required")
    @Size(max = 100, message = "Provider name cannot exceed 100 characters")
    private String providerName;

    @NotBlank(message = "Key identifier or label is required")
    @Size(max = 100, message = "Key identifier cannot exceed 100 characters")
    private String keyIdentifier;

    @NotNull(message = "Environment is required")
    private Environment environment = Environment.DEVELOPMENT;

    @NotNull(message = "Creation date is required")
    private LocalDate creationDate;

    @NotNull(message = "Expiration date is required")
    private LocalDate expirationDate;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    private Long organizationId;

    public ApiKeyRequest() {
    }

    public ApiKeyRequest(String apiName, String providerName, String keyIdentifier, Environment environment,
                         LocalDate creationDate, LocalDate expirationDate, String description, Long organizationId) {
        this.apiName = apiName;
        this.providerName = providerName;
        this.keyIdentifier = keyIdentifier;
        this.environment = environment;
        this.creationDate = creationDate;
        this.expirationDate = expirationDate;
        this.description = description;
        this.organizationId = organizationId;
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

    public String getKeyIdentifier() {
        return keyIdentifier;
    }

    public void setKeyIdentifier(String keyIdentifier) {
        this.keyIdentifier = keyIdentifier;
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

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }
}

