package com.sentinel.scheduler;

import com.sentinel.dto.EmailDispatchSummary;
import com.sentinel.dto.ExpirationScanResult;
import com.sentinel.service.ExpirationEngineService;
import com.sentinel.service.ReminderEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpirationCheckSchedulerTest {

    @Mock
    private ExpirationEngineService expirationEngineService;

    @Mock
    private ReminderEngineService reminderEngineService;

    @InjectMocks
    private ExpirationCheckScheduler scheduler;

    private ExpirationScanResult mockScanResult;
    private EmailDispatchSummary mockEmailSummary;

    @BeforeEach
    void setUp() {
        mockScanResult = new ExpirationScanResult(10, 5, 2, 1, 1, 1, 3, "Scan complete");
        mockEmailSummary = new EmailDispatchSummary(10, 4, 1, 1, 0);
    }

    @Test
    @DisplayName("Scheduled run triggers key expiration check and reminder processing")
    void testRunScheduledExpirationCheck() {
        when(expirationEngineService.checkAndUpdateAllKeyStatuses()).thenReturn(mockScanResult);
        when(reminderEngineService.processAllPendingReminders()).thenReturn(mockEmailSummary);

        scheduler.runScheduledExpirationCheck();

        verify(expirationEngineService, times(1)).checkAndUpdateAllKeyStatuses();
        verify(reminderEngineService, times(1)).processAllPendingReminders();

        assertThat(scheduler.getLastRunTimestamp()).isNotNull();
        assertThat(scheduler.getLastScanResult()).isEqualTo(mockScanResult);
        assertThat(scheduler.getLastEmailSummary()).isEqualTo(mockEmailSummary);
    }

    @Test
    @DisplayName("Manual check triggers key expiration check and reminder processing")
    void testTriggerManualCheck() {
        when(expirationEngineService.checkAndUpdateAllKeyStatuses()).thenReturn(mockScanResult);
        when(reminderEngineService.processAllPendingReminders()).thenReturn(mockEmailSummary);

        ExpirationScanResult result = scheduler.triggerManualCheck();

        verify(expirationEngineService, times(1)).checkAndUpdateAllKeyStatuses();
        verify(reminderEngineService, times(1)).processAllPendingReminders();

        assertThat(result).isNotNull();
        assertThat(result.getTotalKeysScanned()).isEqualTo(10);
        assertThat(scheduler.getLastRunTimestamp()).isNotNull();
        assertThat(scheduler.getLastEmailSummary().getEmailsSent()).isEqualTo(4);
    }
}
