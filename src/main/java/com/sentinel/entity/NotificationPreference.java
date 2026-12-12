package com.sentinel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "notify_30_days", nullable = false)
    private boolean notify30Days = true;

    @Column(name = "notify_15_days", nullable = false)
    private boolean notify15Days = true;

    @Column(name = "notify_7_days", nullable = false)
    private boolean notify7Days = true;

    @Column(name = "notify_3_days", nullable = false)
    private boolean notify3Days = true;

    @Column(name = "notify_1_day", nullable = false)
    private boolean notify1Day = true;

    @Column(name = "notify_on_expiry", nullable = false)
    private boolean notifyOnExpiry = true;

    @Column(name = "email_channel", nullable = false)
    private boolean emailChannel = true;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public NotificationPreference() {
    }

    public NotificationPreference(User user) {
        this.user = user;
        this.notify30Days = true;
        this.notify15Days = true;
        this.notify7Days = true;
        this.notify3Days = true;
        this.notify1Day = true;
        this.notifyOnExpiry = true;
        this.emailChannel = true;
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    protected void onPersistOrUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isNotify30Days() {
        return notify30Days;
    }

    public void setNotify30Days(boolean notify30Days) {
        this.notify30Days = notify30Days;
    }

    public boolean isNotify15Days() {
        return notify15Days;
    }

    public void setNotify15Days(boolean notify15Days) {
        this.notify15Days = notify15Days;
    }

    public boolean isNotify7Days() {
        return notify7Days;
    }

    public void setNotify7Days(boolean notify7Days) {
        this.notify7Days = notify7Days;
    }

    public boolean isNotify3Days() {
        return notify3Days;
    }

    public void setNotify3Days(boolean notify3Days) {
        this.notify3Days = notify3Days;
    }

    public boolean isNotify1Day() {
        return notify1Day;
    }

    public void setNotify1Day(boolean notify1Day) {
        this.notify1Day = notify1Day;
    }

    public boolean isNotifyOnExpiry() {
        return notifyOnExpiry;
    }

    public void setNotifyOnExpiry(boolean notifyOnExpiry) {
        this.notifyOnExpiry = notifyOnExpiry;
    }

    public boolean isEmailChannel() {
        return emailChannel;
    }

    public void setEmailChannel(boolean emailChannel) {
        this.emailChannel = emailChannel;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

