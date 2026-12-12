package com.sentinel.dto;

import com.sentinel.entity.enums.NotificationType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class NotificationHistoryResponse {

    private Long id;
    private Long apiKeyId;
    private String apiName;
    private String providerName;
    private String maskedKey;
    private String recipientEmail;
    private NotificationType notificationType;
    private String notificationTypeDisplay;
    private LocalDate targetExpirationDate;
    private String status;
    private String errorMessage;
    private LocalDateTime sentAt;

    public NotificationHistoryResponse() {
    }

    public NotificationHistoryResponse(Long id, Long apiKeyId, String apiName, String providerName,
                                       String maskedKey, String recipientEmail, NotificationType notificationType,
                                       String notificationTypeDisplay, LocalDate targetExpirationDate,
                                       String status, String errorMessage, LocalDateTime sentAt) {
        this.id = id;
        this.apiKeyId = apiKeyId;
        this.apiName = apiName;
        this.providerName = providerName;
        this.maskedKey = maskedKey;
        this.recipientEmail = recipientEmail;
        this.notificationType = notificationType;
        this.notificationTypeDisplay = notificationTypeDisplay;
        this.targetExpirationDate = targetExpirationDate;
        this.status = status;
        this.errorMessage = errorMessage;
        this.sentAt = sentAt;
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

    public String getMaskedKey() {
        return maskedKey;
    }

    public void setMaskedKey(String maskedKey) {
        this.maskedKey = maskedKey;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public String getNotificationTypeDisplay() {
        return notificationTypeDisplay;
    }

    public void setNotificationTypeDisplay(String notificationTypeDisplay) {
        this.notificationTypeDisplay = notificationTypeDisplay;
    }

    public LocalDate getTargetExpirationDate() {
        return targetExpirationDate;
    }

    public void setTargetExpirationDate(LocalDate targetExpirationDate) {
        this.targetExpirationDate = targetExpirationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}

