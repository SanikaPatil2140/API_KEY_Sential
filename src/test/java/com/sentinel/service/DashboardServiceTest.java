package com.sentinel.service;

import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.dto.DashboardSummaryResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.NotificationHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private NotificationHistoryRepository historyRepository;

    @Mock
    private ApiKeyService apiKeyService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private DashboardService dashboardService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("dashboardUser", "dash@sentinel.com", "pass", "Dash User", Role.ROLE_USER);
        sampleUser.setId(5L);
    }

    @Test
    @DisplayName("Should aggregate accurate dashboard summary metrics, provider distribution, and upcoming expirations")
    void getDashboardSummary_Success() {
        LocalDate today = LocalDate.now();

        ApiKey keyActive = new ApiKey(sampleUser, null, "AWS Key", "AWS", "ak_••••1111", Environment.PRODUCTION,
                today.minusDays(10), today.plusDays(60), null, KeyStatus.ACTIVE);
        keyActive.setId(1L);

        ApiKey keyExpiring = new ApiKey(sampleUser, null, "OpenAI Key", "OpenAI", "sk_••••2222", Environment.DEVELOPMENT,
                today.minusDays(5), today.plusDays(20), null, KeyStatus.EXPIRING_SOON);
        keyExpiring.setId(2L);

        ApiKey keyCritical = new ApiKey(sampleUser, null, "Stripe Key", "Stripe", "rk_••••3333", Environment.PRODUCTION,
                today.minusDays(15), today.plusDays(2), null, KeyStatus.CRITICAL);
        keyCritical.setId(3L);

        ApiKey keyExpired = new ApiKey(sampleUser, null, "Google Key", "Google", "AIza••••4444", Environment.TESTING,
                today.minusDays(30), today.minusDays(1), null, KeyStatus.EXPIRED);
        keyExpired.setId(4L);

        when(authService.getCurrentAuthenticatedUser()).thenReturn(sampleUser);
        when(apiKeyRepository.findByUserId(5L)).thenReturn(List.of(keyActive, keyExpiring, keyCritical, keyExpired));
        when(historyRepository.findByApiKeyUserIdOrderBySentAtDesc(5L)).thenReturn(Collections.emptyList());

        // Mock apiKeyService.mapToResponse
        when(apiKeyService.mapToResponse(keyActive)).thenReturn(new ApiKeyResponse(
                1L, "AWS Key", "AWS", "ak_••••1111", Environment.PRODUCTION,
                today.minusDays(10), today.plusDays(60), null, KeyStatus.ACTIVE, 60, "bg-success",
                null, null, 5L, "dashboardUser", null, null));

        when(apiKeyService.mapToResponse(keyExpiring)).thenReturn(new ApiKeyResponse(
                2L, "OpenAI Key", "OpenAI", "sk_••••2222", Environment.DEVELOPMENT,
                today.minusDays(5), today.plusDays(20), null, KeyStatus.EXPIRING_SOON, 20, "bg-info text-dark",
                null, null, 5L, "dashboardUser", null, null));

        when(apiKeyService.mapToResponse(keyCritical)).thenReturn(new ApiKeyResponse(
                3L, "Stripe Key", "Stripe", "rk_••••3333", Environment.PRODUCTION,
                today.minusDays(15), today.plusDays(2), null, KeyStatus.CRITICAL, 2, "bg-danger",
                null, null, 5L, "dashboardUser", null, null));

        when(apiKeyService.mapToResponse(keyExpired)).thenReturn(new ApiKeyResponse(
                4L, "Google Key", "Google", "AIza••••4444", Environment.TESTING,
                today.minusDays(30), today.minusDays(1), null, KeyStatus.EXPIRED, -1, "bg-secondary",
                null, null, 5L, "dashboardUser", null, null));

        DashboardSummaryResponse summary = dashboardService.getDashboardSummary();

        assertNotNull(summary);
        assertEquals(4, summary.getTotalKeys());
        assertEquals(1, summary.getActiveKeys());
        assertEquals(1, summary.getExpiringSoonKeys());
        assertEquals(1, summary.getCriticalKeys());
        assertEquals(1, summary.getExpiredKeys());
        assertEquals(0, summary.getWarningKeys());

        // Check provider distribution
        assertEquals(4, summary.getProviderDistribution().size());
        assertEquals(1L, summary.getProviderDistribution().get("AWS"));
        assertEquals(1L, summary.getProviderDistribution().get("OpenAI"));
        assertEquals(1L, summary.getProviderDistribution().get("Stripe"));
        assertEquals(1L, summary.getProviderDistribution().get("Google"));

        // Check upcoming expiring keys (Key 3 with 2 days remaining, then Key 2 with 20 days remaining)
        assertEquals(2, summary.getUpcomingExpiringKeys().size());
        assertEquals(3L, summary.getUpcomingExpiringKeys().get(0).getId());
        assertEquals(2L, summary.getUpcomingExpiringKeys().get(1).getId());
    }
}

