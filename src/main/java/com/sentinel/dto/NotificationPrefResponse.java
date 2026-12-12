package com.sentinel.dto;

import java.time.LocalDateTime;

public class NotificationPrefResponse {

    private Long id;
    private Long userId;
    private boolean notify30Days;
    private boolean notify15Days;
    private boolean notify7Days;
    private boolean notify3Days;
    private boolean notify1Day;
    private boolean notifyOnExpiry;
    private boolean emailChannel;
    private LocalDateTime updatedAt;

    public NotificationPrefResponse() {
    }

    public NotificationPrefResponse(Long id, Long userId, boolean notify30Days, boolean notify15Days,
                                    boolean notify7Days, boolean notify3Days, boolean notify1Day,
                                    boolean notifyOnExpiry, boolean emailChannel, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.notify30Days = notify30Days;
        this.notify15Days = notify15Days;
        this.notify7Days = notify7Days;
        this.notify3Days = notify3Days;
        this.notify1Day = notify1Day;
        this.notifyOnExpiry = notifyOnExpiry;
        this.emailChannel = emailChannel;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

