package com.sentinel.service;

import com.sentinel.dto.EmailDispatchSummary;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.NotificationHistory;
import com.sentinel.entity.NotificationPreference;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.NotificationType;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.NotificationHistoryRepository;
import com.sentinel.repository.NotificationPreferenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReminderEngineService {

    private static final Logger log = LoggerFactory.getLogger(ReminderEngineService.class);

    private final ApiKeyRepository apiKeyRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final NotificationHistoryRepository historyRepository;
    private final EmailNotificationService emailNotificationService;

    public ReminderEngineService(ApiKeyRepository apiKeyRepository,
                                 NotificationPreferenceRepository preferenceRepository,
                                 NotificationHistoryRepository historyRepository,
                                 EmailNotificationService emailNotificationService) {
        this.apiKeyRepository = apiKeyRepository;
        this.preferenceRepository = preferenceRepository;
        this.historyRepository = historyRepository;
        this.emailNotificationService = emailNotificationService;
    }

    /**
     * Iterates over all active or expiring API keys and evaluates milestone reminders.
     */
    @Transactional
    public EmailDispatchSummary processAllPendingReminders() {
        log.info("Starting automated reminder dispatch evaluation...");
        List<ApiKey> activeKeys = apiKeyRepository.findAllActiveOrExpiringKeys();

        int totalEvaluated = activeKeys.size();
        int emailsSent = 0;
        int skippedPreferences = 0;
        int skippedDuplicates = 0;
        int failures = 0;

        LocalDate today = LocalDate.now();

        for (ApiKey key : activeKeys) {
            long daysRemaining = ChronoUnit.DAYS.between(today, key.getExpirationDate());
            NotificationType dueMilestone = determineDueMilestone(daysRemaining);

            if (dueMilestone == null) {
                continue; // Not on an alert milestone day
            }

            User recipientUser = key.getUser();
            String recipientEmail = recipientUser.getEmail();

            // 1. Check user notification preferences
            NotificationPreference pref = preferenceRepository.findByUserId(recipientUser.getId())
                    .orElseGet(() -> new NotificationPreference(recipientUser));

            if (!isMilestoneEnabledInPreferences(pref, dueMilestone)) {
                log.debug("Skipping reminder for key #{}: user has disabled notifications for milestone {}",
                        key.getId(), dueMilestone);
                skippedPreferences++;
                continue;
            }

            // 2. Idempotency Check: Prevent duplicate reminders for same key, cycle, and milestone
            LocalDate targetExpirationDate = key.getExpirationDate();
            boolean alreadySent = historyRepository
                    .existsByApiKeyIdAndRecipientEmailAndNotificationTypeAndTargetExpirationDate(
                            key.getId(), recipientEmail, dueMilestone, targetExpirationDate
                    );

            if (alreadySent) {
                log.debug("Idempotency match: reminder for key #{}, milestone {}, cycle {} already dispatched. Skipping.",
                        key.getId(), dueMilestone, targetExpirationDate);
                skippedDuplicates++;
                continue;
            }

            // 3. Dispatch Email & Record History
            String milestoneLabel = formatMilestoneLabel(dueMilestone, daysRemaining);
            try {
                emailNotificationService.sendExpirationReminderEmail(
                        recipientEmail, key, daysRemaining, milestoneLabel
                );

                NotificationHistory historyRecord = new NotificationHistory(
                        key, recipientEmail, dueMilestone, targetExpirationDate, "SENT", null
                );
                historyRepository.save(historyRecord);
                emailsSent++;
            } catch (Exception ex) {
                log.error("Failed to send reminder email for key #{}: {}", key.getId(), ex.getMessage());
                NotificationHistory failedRecord = new NotificationHistory(
                        key, recipientEmail, dueMilestone, targetExpirationDate, "FAILED", ex.getMessage()
                );
                historyRepository.save(failedRecord);
                failures++;
            }
        }

        log.info("Reminder dispatch cycle finished. Evaluated: {}, Sent: {}, Skipped (Prefs): {}, Skipped (Dupes): {}, Failures: {}",
                totalEvaluated, emailsSent, skippedPreferences, skippedDuplicates, failures);

        return new EmailDispatchSummary(totalEvaluated, emailsSent, skippedPreferences, skippedDuplicates, failures);
    }

    /**
     * Determines which milestone applies for the given number of remaining days.
     * Milestones: 30, 15, 7, 3, 1, 0 days.
     */
    public NotificationType determineDueMilestone(long daysRemaining) {
        if (daysRemaining == 30) return NotificationType.DAYS_30;
        if (daysRemaining == 15) return NotificationType.DAYS_15;
        if (daysRemaining == 7)  return NotificationType.DAYS_7;
        if (daysRemaining == 3)  return NotificationType.DAYS_3;
        if (daysRemaining == 1)  return NotificationType.DAYS_1;
        if (daysRemaining == 0)  return NotificationType.EXPIRED;
        return null;
    }

    /**
     * Verifies if the milestone is enabled in the recipient's preferences.
     */
    public boolean isMilestoneEnabledInPreferences(NotificationPreference pref, NotificationType milestone) {
        if (!pref.isEmailChannel()) {
            return false;
        }

        return switch (milestone) {
            case DAYS_30 -> pref.isNotify30Days();
            case DAYS_15 -> pref.isNotify15Days();
            case DAYS_7 -> pref.isNotify7Days();
            case DAYS_3 -> pref.isNotify3Days();
            case DAYS_1 -> pref.isNotify1Day();
            case EXPIRED -> pref.isNotifyOnExpiry();
        };
    }

    private String formatMilestoneLabel(NotificationType type, long daysRemaining) {
        return switch (type) {
            case DAYS_30 -> "30 Days Advance Notice";
            case DAYS_15 -> "15 Days Advance Notice";
            case DAYS_7 -> "7 Days Warning Notice";
            case DAYS_3 -> "3 Days Critical Notice";
            case DAYS_1 -> "1 Day Critical Notice";
            case EXPIRED -> "Expired on Target Date";
        };
    }
}

