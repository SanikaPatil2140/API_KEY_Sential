package com.sentinel.integration;

import com.sentinel.dto.EmailDispatchSummary;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.NotificationPreference;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.NotificationHistoryRepository;
import com.sentinel.repository.NotificationPreferenceRepository;
import com.sentinel.repository.UserRepository;
import com.sentinel.service.EmailNotificationService;
import com.sentinel.service.ReminderEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.mail.host=localhost"
})
class NotificationIdempotencyIntegrationTest {

    @Autowired
    private ReminderEngineService reminderEngineService;

    @Autowired
    private ApiKeyRepository apiKeyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationPreferenceRepository preferenceRepository;

    @Autowired
    private NotificationHistoryRepository historyRepository;

    @MockBean
    private EmailNotificationService emailNotificationService;

    private ApiKey testKey;
    private User testUser;

    @BeforeEach
    void setUp() {
        historyRepository.deleteAll();
        apiKeyRepository.deleteAll();
        preferenceRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User("tester", "tester@sentinel.com", "pass", "Tester", Role.ROLE_USER);
        testUser = userRepository.save(testUser);

        NotificationPreference pref = new NotificationPreference(testUser);
        preferenceRepository.save(pref);

        // Key with expiration exactly 7 days from today (triggers 7-day milestone)
        LocalDate targetExpiry = LocalDate.now().plusDays(7);
        testKey = new ApiKey(
                testUser, null, "GitHub Integration", "GitHub", "ghp_••••7777",
                Environment.PRODUCTION, LocalDate.now().minusDays(10), targetExpiry,
                "OAuth Key", KeyStatus.WARNING
        );
        testKey = apiKeyRepository.save(testKey);
    }

    @Test
    @DisplayName("Should send reminder on first run, and prevent duplicate reminder on second run")
    void idempotency_PreventsDuplicateReminderEmails() {
        // --- FIRST RUN ---
        EmailDispatchSummary firstRun = reminderEngineService.processAllPendingReminders();

        assertEquals(1, firstRun.getEmailsSent(), "First run should dispatch exactly 1 email");
        assertEquals(0, firstRun.getSkippedDuplicates(), "First run should not encounter any duplicate");
        assertEquals(1, historyRepository.count(), "Exactly 1 record should be in notification_history");

        // Verify mailSender called once
        verify(emailNotificationService, times(1))
                .sendExpirationReminderEmail(anyString(), any(ApiKey.class), anyLong(), anyString());

        // --- SECOND RUN (Simulating same day second cron or manual check) ---
        EmailDispatchSummary secondRun = reminderEngineService.processAllPendingReminders();

        assertEquals(0, secondRun.getEmailsSent(), "Second run must send 0 emails");
        assertEquals(1, secondRun.getSkippedDuplicates(), "Second run must detect and skip the duplicate");
        assertEquals(1, historyRepository.count(), "Notification history count must remain 1 without duplicates");

        // Verify mailSender was NOT called a second time
        verify(emailNotificationService, times(1))
                .sendExpirationReminderEmail(anyString(), any(ApiKey.class), anyLong(), anyString());
    }
}

