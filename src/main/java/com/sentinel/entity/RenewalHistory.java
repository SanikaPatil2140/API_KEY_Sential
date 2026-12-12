package com.sentinel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "renewal_history")
public class RenewalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_key_id", nullable = false)
    private ApiKey apiKey;

    @Column(name = "previous_expiration_date", nullable = false)
    private LocalDate previousExpirationDate;

    @Column(name = "new_expiration_date", nullable = false)
    private LocalDate newExpirationDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "renewed_by_user_id", nullable = false)
    private User renewedByUser;

    @Column(name = "renewal_date", nullable = false)
    private LocalDateTime renewalDate;

    @Column(length = 255)
    private String notes;

    public RenewalHistory() {
    }

    public RenewalHistory(ApiKey apiKey, LocalDate previousExpirationDate, LocalDate newExpirationDate,
                          User renewedByUser, String notes) {
        this.apiKey = apiKey;
        this.previousExpirationDate = previousExpirationDate;
        this.newExpirationDate = newExpirationDate;
        this.renewedByUser = renewedByUser;
        this.notes = notes;
        this.renewalDate = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.renewalDate == null) {
            this.renewalDate = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ApiKey getApiKey() {
        return apiKey;
    }

    public void setApiKey(ApiKey apiKey) {
        this.apiKey = apiKey;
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

    public User getRenewedByUser() {
        return renewedByUser;
    }

    public void setRenewedByUser(User renewedByUser) {
        this.renewedByUser = renewedByUser;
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

