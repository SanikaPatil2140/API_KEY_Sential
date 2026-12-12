package com.sentinel.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ApiKeyRenewalRequest {

    @NotNull(message = "New expiration date is required")
    @Future(message = "New expiration date must be in the future")
    private LocalDate newExpirationDate;

    @Size(max = 100, message = "New key identifier cannot exceed 100 characters")
    private String newKeyIdentifier;

    @Size(max = 255, message = "Notes cannot exceed 255 characters")
    private String notes;

    public ApiKeyRenewalRequest() {
    }

    public ApiKeyRenewalRequest(LocalDate newExpirationDate, String newKeyIdentifier, String notes) {
        this.newExpirationDate = newExpirationDate;
        this.newKeyIdentifier = newKeyIdentifier;
        this.notes = notes;
    }

    public LocalDate getNewExpirationDate() {
        return newExpirationDate;
    }

    public void setNewExpirationDate(LocalDate newExpirationDate) {
        this.newExpirationDate = newExpirationDate;
    }

    public String getNewKeyIdentifier() {
        return newKeyIdentifier;
    }

    public void setNewKeyIdentifier(String newKeyIdentifier) {
        this.newKeyIdentifier = newKeyIdentifier;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

