package com.sentinel.dto;

import jakarta.validation.constraints.NotNull;

public class NotificationPrefRequest {

    @NotNull
    private Boolean notify30Days = true;

    @NotNull
    private Boolean notify15Days = true;

    @NotNull
    private Boolean notify7Days = true;

    @NotNull
    private Boolean notify3Days = true;

    @NotNull
    private Boolean notify1Day = true;

    @NotNull
    private Boolean notifyOnExpiry = true;

    @NotNull
    private Boolean emailChannel = true;

    public NotificationPrefRequest() {
    }

    public NotificationPrefRequest(Boolean notify30Days, Boolean notify15Days, Boolean notify7Days,
                                   Boolean notify3Days, Boolean notify1Day, Boolean notifyOnExpiry,
                                   Boolean emailChannel) {
        this.notify30Days = notify30Days != null ? notify30Days : true;
        this.notify15Days = notify15Days != null ? notify15Days : true;
        this.notify7Days = notify7Days != null ? notify7Days : true;
        this.notify3Days = notify3Days != null ? notify3Days : true;
        this.notify1Day = notify1Day != null ? notify1Day : true;
        this.notifyOnExpiry = notifyOnExpiry != null ? notifyOnExpiry : true;
        this.emailChannel = emailChannel != null ? emailChannel : true;
    }

    public Boolean getNotify30Days() {
        return notify30Days;
    }

    public void setNotify30Days(Boolean notify30Days) {
        this.notify30Days = notify30Days;
    }

    public Boolean getNotify15Days() {
        return notify15Days;
    }

    public void setNotify15Days(Boolean notify15Days) {
        this.notify15Days = notify15Days;
    }

    public Boolean getNotify7Days() {
        return notify7Days;
    }

    public void setNotify7Days(Boolean notify7Days) {
        this.notify7Days = notify7Days;
    }

    public Boolean getNotify3Days() {
        return notify3Days;
    }

    public void setNotify3Days(Boolean notify3Days) {
        this.notify3Days = notify3Days;
    }

    public Boolean getNotify1Day() {
        return notify1Day;
    }

    public void setNotify1Day(Boolean notify1Day) {
        this.notify1Day = notify1Day;
    }

    public Boolean getNotifyOnExpiry() {
        return notifyOnExpiry;
    }

    public void setNotifyOnExpiry(Boolean notifyOnExpiry) {
        this.notifyOnExpiry = notifyOnExpiry;
    }

    public Boolean getEmailChannel() {
        return emailChannel;
    }

    public void setEmailChannel(Boolean emailChannel) {
        this.emailChannel = emailChannel;
    }
}

