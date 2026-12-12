package com.sentinel.scheduler;

import com.sentinel.dto.EmailDispatchSummary;
import com.sentinel.dto.ExpirationScanResult;
import com.sentinel.service.ExpirationEngineService;
import com.sentinel.service.ReminderEngineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ExpirationCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpirationCheckScheduler.class);

    private final ExpirationEngineService expirationEngineService;
    private final ReminderEngineService reminderEngineService;

    @Value("${app.scheduler.expiration-cron:0 0 9 * * ?}")
    private String cronExpression;

    @Value("${app.scheduler.timezone:Asia/Kolkata}")
    private String configuredTimezone;

    private LocalDateTime lastRunTimestamp;
    private ExpirationScanResult lastScanResult;
    private EmailDispatchSummary lastEmailSummary;

    public ExpirationCheckScheduler(ExpirationEngineService expirationEngineService,
                                   ReminderEngineService reminderEngineService) {
        this.expirationEngineService = expirationEngineService;
        this.reminderEngineService = reminderEngineService;
    }

    /**
     * Executes daily at 9:00 AM in the Asia/Kolkata timezone.
     * Evaluates expiration dates across all stored keys, updates statuses,
     * and dispatches email notifications according to configured user preferences.
     */
    @Scheduled(cron = "${app.scheduler.expiration-cron}", zone = "${app.scheduler.timezone}")
    public void runScheduledExpirationCheck() {
        log.info("⏰ [CRON TRIGGERED] Executing automated daily API key expiration check (Timezone: {})...", configuredTimezone);
        this.lastRunTimestamp = LocalDateTime.now();
        this.lastScanResult = expirationEngineService.checkAndUpdateAllKeyStatuses();
        this.lastEmailSummary = reminderEngineService.processAllPendingReminders();
        log.info("⏰ Automated daily check finished at {}. Emails Sent: {}, Failures: {}",
                lastRunTimestamp, lastEmailSummary.getEmailsSent(), lastEmailSummary.getFailures());
    }

    /**
     * Allows manual or programmatic trigger for immediate on-demand verification.
     */
    public ExpirationScanResult triggerManualCheck() {
        log.info("Manual expiration & reminder scan triggered");
        this.lastRunTimestamp = LocalDateTime.now();
        this.lastScanResult = expirationEngineService.checkAndUpdateAllKeyStatuses();
        this.lastEmailSummary = reminderEngineService.processAllPendingReminders();
        return this.lastScanResult;
    }

    public LocalDateTime getLastRunTimestamp() {
        return lastRunTimestamp;
    }

    public ExpirationScanResult getLastScanResult() {
        return lastScanResult;
    }

    public EmailDispatchSummary getLastEmailSummary() {
        return lastEmailSummary;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public String getConfiguredTimezone() {
        return configuredTimezone;
    }
}

