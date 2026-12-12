package com.sentinel.service;

import com.sentinel.dto.ExpirationScanResult;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.repository.ApiKeyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpirationEngineServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @InjectMocks
    private ExpirationEngineService expirationEngineService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("tester", "test@sentinel.com", "hash", "Tester", Role.ROLE_USER);
        sampleUser.setId(1L);
    }

    @Test
    @DisplayName("Should accurately calculate days remaining across past, present, and future dates")
    void calculateDaysRemaining_AccurateCalculations() {
        LocalDate today = LocalDate.now();

        assertEquals(10, expirationEngineService.calculateDaysRemaining(today.plusDays(10)));
        assertEquals(0, expirationEngineService.calculateDaysRemaining(today));
        assertEquals(-5, expirationEngineService.calculateDaysRemaining(today.minusDays(5)));
        assertEquals(0, expirationEngineService.calculateDaysRemaining(null));
    }

    @Test
    @DisplayName("Should evaluate all required status threshold scenarios accurately")
    void evaluateStatus_AllThresholdScenarios() {
        LocalDate today = LocalDate.now();

        // Scenario 1: > 30 days -> ACTIVE
        assertEquals(KeyStatus.ACTIVE, expirationEngineService.evaluateStatus(today.plusDays(45)));
        assertEquals(KeyStatus.ACTIVE, expirationEngineService.evaluateStatus(today.plusDays(31)));

        // Scenario 2: 8–30 days -> EXPIRING_SOON
        assertEquals(KeyStatus.EXPIRING_SOON, expirationEngineService.evaluateStatus(today.plusDays(30)));
        assertEquals(KeyStatus.EXPIRING_SOON, expirationEngineService.evaluateStatus(today.plusDays(15)));
        assertEquals(KeyStatus.EXPIRING_SOON, expirationEngineService.evaluateStatus(today.plusDays(8)));

        // Scenario 3: 4–7 days -> WARNING
        assertEquals(KeyStatus.WARNING, expirationEngineService.evaluateStatus(today.plusDays(7)));
        assertEquals(KeyStatus.WARNING, expirationEngineService.evaluateStatus(today.plusDays(5)));
        assertEquals(KeyStatus.WARNING, expirationEngineService.evaluateStatus(today.plusDays(4)));

        // Scenario 4: 1–3 days -> CRITICAL
        assertEquals(KeyStatus.CRITICAL, expirationEngineService.evaluateStatus(today.plusDays(3)));
        assertEquals(KeyStatus.CRITICAL, expirationEngineService.evaluateStatus(today.plusDays(2)));
        assertEquals(KeyStatus.CRITICAL, expirationEngineService.evaluateStatus(today.plusDays(1)));

        // Scenario 5: <= 0 days -> EXPIRED
        assertEquals(KeyStatus.EXPIRED, expirationEngineService.evaluateStatus(today));
        assertEquals(KeyStatus.EXPIRED, expirationEngineService.evaluateStatus(today.minusDays(1)));
        assertEquals(KeyStatus.EXPIRED, expirationEngineService.evaluateStatus(today.minusDays(30)));
    }

    @Test
    @DisplayName("Should perform batch scan, detect status transitions, and update database records")
    void checkAndUpdateAllKeyStatuses_BatchUpdateTransitions() {
        LocalDate today = LocalDate.now();

        ApiKey key1 = new ApiKey(sampleUser, null, "Key One", "AWS", "ak_••••1111", Environment.PRODUCTION,
                today.minusDays(30), today.plusDays(5), "Desc", KeyStatus.ACTIVE);
        key1.setId(10L);

        ApiKey key2 = new ApiKey(sampleUser, null, "Key Two", "GCP", "ak_••••2222", Environment.DEVELOPMENT,
                today.minusDays(60), today.minusDays(1), "Desc", KeyStatus.WARNING);
        key2.setId(20L);

        ApiKey key3 = new ApiKey(sampleUser, null, "Key Three", "GitHub", "ghp_••••3333", Environment.STAGING,
                today, today.plusDays(90), "Desc", KeyStatus.ACTIVE);
        key3.setId(30L);

        when(apiKeyRepository.findAll()).thenReturn(List.of(key1, key2, key3));

        ExpirationScanResult result = expirationEngineService.checkAndUpdateAllKeyStatuses();

        assertNotNull(result);
        assertEquals(3, result.getTotalKeysScanned());
        assertEquals(2, result.getStatusUpdatedCount());
        assertEquals(1, result.getActiveCount());
        assertEquals(1, result.getWarningCount());
        assertEquals(1, result.getExpiredCount());

        assertEquals(KeyStatus.WARNING, key1.getStatus());
        assertEquals(KeyStatus.EXPIRED, key2.getStatus());
        assertEquals(KeyStatus.ACTIVE, key3.getStatus());

        verify(apiKeyRepository, times(1)).save(key1);
        verify(apiKeyRepository, times(1)).save(key2);
        verify(apiKeyRepository, never()).save(key3);
    }
}

