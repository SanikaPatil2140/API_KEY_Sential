package com.sentinel.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RenewalHistoryResponse {

    private Long id;
    private Long apiKeyId;
    private String apiName;
    private String providerName;
    private LocalDate previousExpirationDate;
    private LocalDate newExpirationDate;
    private Long renewedByUserId;
    private String renewedByUsername;
    private String renewedByFullName;
    private LocalDateTime renewalDate;
    private String notes;

    public RenewalHistoryResponse() {
    }

    public RenewalHistoryResponse(Long id, Long apiKeyId, String apiName, String providerName,
                                  LocalDate previousExpirationDate, LocalDate newExpirationDate,
                                  Long renewedByUserId, String renewedByUsername, String renewedByFullName,
                                  LocalDateTime renewalDate, String notes) {
        this.id = id;
        this.apiKeyId = apiKeyId;
        this.apiName = apiName;
        this.providerName = providerName;
        this.previousExpirationDate = previousExpirationDate;
        this.newExpirationDate = newExpirationDate;
        this.renewedByUserId = renewedByUserId;
        this.renewedByUsername = renewedByUsername;
        this.renewedByFullName = renewedByFullName;
        this.renewalDate = renewalDate;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getApiKeyId() {
        return apiKeyId;
    }

    public void setApiKeyId(Long apiKeyId) {
        this.apiKeyId = apiKeyId;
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

    public LocalDate getPreviousExpirationDate() {
        return previousExpirationDate;
    }

    public void setPreviousExpirationDate(LocalDate previousExpirationDate) {
        this.previousExpirationDate = previousExpirationDate;
    }

    public LocalDate getNewExpirationDate() {
        return newExpirationDate;
    }

    public void setNewExpirationDate(LocalDate newExpirationDate) {
        this.newExpirationDate = newExpirationDate;
    }

    public Long getRenewedByUserId() {
        return renewedByUserId;
    }

    public void setRenewedByUserId(Long renewedByUserId) {
        this.renewedByUserId = renewedByUserId;
    }

    public String getRenewedByUsername() {
        return renewedByUsername;
    }

    public void setRenewedByUsername(String renewedByUsername) {
        this.renewedByUsername = renewedByUsername;
    }

    public String getRenewedByFullName() {
        return renewedByFullName;
    }

    public void setRenewedByFullName(String renewedByFullName) {
        this.renewedByFullName = renewedByFullName;
    }

    public LocalDateTime getRenewalDate() {
        return renewalDate;
    }

    public void setRenewalDate(LocalDateTime renewalDate) {
        this.renewalDate = renewalDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

