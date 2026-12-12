package com.sentinel.service;

import com.sentinel.dto.EmailDispatchSummary;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.NotificationHistory;
import com.sentinel.entity.NotificationPreference;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.NotificationType;
import com.sentinel.entity.enums.Role;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.NotificationHistoryRepository;
import com.sentinel.repository.NotificationPreferenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderEngineServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private NotificationPreferenceRepository preferenceRepository;

    @Mock
    private NotificationHistoryRepository historyRepository;

    @Mock
    private EmailNotificationService emailNotificationService;

    @InjectMocks
    private ReminderEngineService reminderEngineService;

    private User sampleUser;
    private NotificationPreference defaultPref;

    @BeforeEach
    void setUp() {
        sampleUser = new User("devuser", "dev@sentinel.com", "pass", "Developer", Role.ROLE_USER);
        sampleUser.setId(10L);

        defaultPref = new NotificationPreference(sampleUser);
    }

    @Test
    @DisplayName("Should successfully dispatch reminder email for key on milestone date and record history")
    void processAllPendingReminders_Success() {
        LocalDate today = LocalDate.now();
        LocalDate targetExpiry = today.plusDays(7); // exactly 7 days milestone

        ApiKey key = new ApiKey(sampleUser, null, "GitHub OAuth App", "GitHub", "ghp_••••7777",
                Environment.PRODUCTION, today.minusDays(10), targetExpiry, "OAuth Key", KeyStatus.WARNING);
        key.setId(100L);

        when(apiKeyRepository.findAllActiveOrExpiringKeys()).thenReturn(List.of(key));
        when(preferenceRepository.findByUserId(10L)).thenReturn(Optional.of(defaultPref));
        when(historyRepository.existsByApiKeyIdAndRecipientEmailAndNotificationTypeAndTargetExpirationDate(
                100L, "dev@sentinel.com", NotificationType.DAYS_7, targetExpiry
        )).thenReturn(false);

        EmailDispatchSummary summary = reminderEngineService.processAllPendingReminders();

        assertNotNull(summary);
        assertEquals(1, summary.getTotalEvaluated());
        assertEquals(1, summary.getEmailsSent());
        assertEquals(0, summary.getSkippedDuplicates());
        assertEquals(0, summary.getFailures());

        // Verify email service invoked
        verify(emailNotificationService, times(1)).sendExpirationReminderEmail(
                eq("dev@sentinel.com"), eq(key), eq(7L), anyString()
        );

        // Verify history saved with status SENT
        verify(historyRepository, times(1)).save(argThat(h ->
                h.getApiKey().getId().equals(100L) &&
                h.getNotificationType() == NotificationType.DAYS_7 &&
                "SENT".equals(h.getStatus())
        ));
    }

    @Test
    @DisplayName("Should skip sending duplicate email if idempotency check matches existing cycle record")
    void processAllPendingReminders_Duplicate_Skipped() {
        LocalDate today = LocalDate.now();
        LocalDate targetExpiry = today.plusDays(3); // 3 days critical milestone

        ApiKey key = new ApiKey(sampleUser, null, "AWS S3 Access", "AWS", "AKIA••••3333",
                Environment.PRODUCTION, today.minusDays(20), targetExpiry, "Storage Key", KeyStatus.CRITICAL);
        key.setId(200L);

        when(apiKeyRepository.findAllActiveOrExpiringKeys()).thenReturn(List.of(key));
        when(preferenceRepository.findByUserId(10L)).thenReturn(Optional.of(defaultPref));
        // Idempotency: already dispatched for this cycle!
        when(historyRepository.existsByApiKeyIdAndRecipientEmailAndNotificationTypeAndTargetExpirationDate(
                200L, "dev@sentinel.com", NotificationType.DAYS_3, targetExpiry
        )).thenReturn(true);

        EmailDispatchSummary summary = reminderEngineService.processAllPendingReminders();

        assertEquals(0, summary.getEmailsSent());
        assertEquals(1, summary.getSkippedDuplicates());

        // Verify email was never sent and no new history record was saved
        verify(emailNotificationService, never()).sendExpirationReminderEmail(any(), any(), anyLong(), any());
        verify(historyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should honor user preferences and skip alert if milestone is disabled")
    void processAllPendingReminders_PreferenceDisabled_Skipped() {
        LocalDate today = LocalDate.now();
        LocalDate targetExpiry = today.plusDays(30); // 30 days milestone

        ApiKey key = new ApiKey(sampleUser, null, "OpenAI API", "OpenAI", "sk-••••9999",
                Environment.DEVELOPMENT, today.minusDays(5), targetExpiry, "Chat key", KeyStatus.ACTIVE);
        key.setId(300L);

        // Disable 30-day notifications in user preferences
        defaultPref.setNotify30Days(false);

        when(apiKeyRepository.findAllActiveOrExpiringKeys()).thenReturn(List.of(key));
        when(preferenceRepository.findByUserId(10L)).thenReturn(Optional.of(defaultPref));

        EmailDispatchSummary summary = reminderEngineService.processAllPendingReminders();

        assertEquals(0, summary.getEmailsSent());
        assertEquals(1, summary.getSkippedPreferences());

        verify(emailNotificationService, never()).sendExpirationReminderEmail(any(), any(), anyLong(), any());
    }

    @Test
    @DisplayName("Should record FAILED notification history if mail delivery fails")
    void processAllPendingReminders_MailException_LogsFailure() {
        LocalDate today = LocalDate.now();
        LocalDate targetExpiry = today.plusDays(1); // 1 day critical milestone

        ApiKey key = new ApiKey(sampleUser, null, "SendGrid API", "Twilio", "SG.••••1111",
                Environment.PRODUCTION, today.minusDays(10), targetExpiry, "Email API", KeyStatus.CRITICAL);
        key.setId(400L);

        when(apiKeyRepository.findAllActiveOrExpiringKeys()).thenReturn(List.of(key));
        when(preferenceRepository.findByUserId(10L)).thenReturn(Optional.of(defaultPref));
        when(historyRepository.existsByApiKeyIdAndRecipientEmailAndNotificationTypeAndTargetExpirationDate(
                400L, "dev@sentinel.com", NotificationType.DAYS_1, targetExpiry
        )).thenReturn(false);

        doThrow(new RuntimeException("SMTP connection timed out"))
                .when(emailNotificationService)
                .sendExpirationReminderEmail(anyString(), any(), anyLong(), anyString());

        EmailDispatchSummary summary = reminderEngineService.processAllPendingReminders();

        assertEquals(0, summary.getEmailsSent());
        assertEquals(1, summary.getFailures());

        // Verify history saved with status FAILED and error message
        verify(historyRepository, times(1)).save(argThat(h ->
                h.getApiKey().getId().equals(400L) &&
                h.getNotificationType() == NotificationType.DAYS_1 &&
                "FAILED".equals(h.getStatus()) &&
                h.getErrorMessage().contains("SMTP connection timed out")
        ));
    }
}

