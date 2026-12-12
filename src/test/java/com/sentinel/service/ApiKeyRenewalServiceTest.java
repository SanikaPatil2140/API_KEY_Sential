package com.sentinel.service;

import com.sentinel.dto.ApiKeyRenewalRequest;
import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.dto.RenewalHistoryResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.RenewalHistory;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.RenewalHistoryRepository;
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
class ApiKeyRenewalServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private RenewalHistoryRepository renewalHistoryRepository;

    @Mock
    private ApiKeyService apiKeyService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ApiKeyRenewalService renewalService;

    private User sampleUser;
    private ApiKey sampleKey;

    @BeforeEach
    void setUp() {
        sampleUser = new User("developer", "dev@sentinel.com", "pass", "Jane Dev", Role.ROLE_USER);
        sampleUser.setId(1L);

        sampleKey = new ApiKey(
                sampleUser, null, "Stripe Production Key", "Stripe", "rk_live_••••1111",
                Environment.PRODUCTION, LocalDate.now().minusDays(30), LocalDate.now().plusDays(2),
                "Production billing", KeyStatus.CRITICAL
        );
        sampleKey.setId(50L);
    }

    @Test
    @DisplayName("Should successfully renew an API key, recalculate status, and record renewal audit history")
    void renewApiKey_Success() {
        LocalDate newExpiry = LocalDate.now().plusDays(365);
        ApiKeyRenewalRequest request = new ApiKeyRenewalRequest(
                newExpiry,
                "rk_live_999988887777",
                "Annual enterprise renewal"
        );

        when(apiKeyService.getApiKeyEntityWithAuth(50L)).thenReturn(sampleKey);
        when(authService.getCurrentAuthenticatedUser()).thenReturn(sampleUser);
        when(apiKeyService.calculateKeyStatus(newExpiry)).thenReturn(KeyStatus.ACTIVE);
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(i -> i.getArgument(0));

        when(apiKeyService.mapToResponse(any(ApiKey.class))).thenReturn(new ApiKeyResponse(
                50L, "Stripe Production Key", "Stripe", "rk_live_••••7777",
                Environment.PRODUCTION, sampleKey.getCreationDate(), newExpiry,
                sampleKey.getDescription(), KeyStatus.ACTIVE, 365, "bg-success",
                null, null, 1L, "developer", null, null
        ));

        ApiKeyResponse response = renewalService.renewApiKey(50L, request);

        assertNotNull(response);
        assertEquals(newExpiry, response.getExpirationDate());
        assertEquals(KeyStatus.ACTIVE, response.getStatus());

        // Verify key updated
        verify(apiKeyRepository).save(sampleKey);
        assertEquals(newExpiry, sampleKey.getExpirationDate());
        assertEquals(KeyStatus.ACTIVE, sampleKey.getStatus());

        // Verify renewal audit record saved
        verify(renewalHistoryRepository).save(argThat(h ->
                h.getApiKey().getId().equals(50L) &&
                h.getPreviousExpirationDate().equals(LocalDate.now().plusDays(2)) &&
                h.getNewExpirationDate().equals(newExpiry) &&
                h.getRenewedByUser().getId().equals(1L) &&
                "Annual enterprise renewal".equals(h.getNotes())
        ));
    }

    @Test
    @DisplayName("Should reject renewal if new expiration date is in the past")
    void renewApiKey_PastDate_ThrowsException() {
        LocalDate pastExpiry = LocalDate.now().minusDays(1);
        ApiKeyRenewalRequest request = new ApiKeyRenewalRequest(pastExpiry, null, "Invalid");

        when(apiKeyService.getApiKeyEntityWithAuth(50L)).thenReturn(sampleKey);
        when(authService.getCurrentAuthenticatedUser()).thenReturn(sampleUser);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> renewalService.renewApiKey(50L, request)
        );

        assertTrue(ex.getMessage().contains("New expiration date must be in the future"));
        verify(apiKeyRepository, never()).save(any());
        verify(renewalHistoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should retrieve historical renewals for a key ordered by renewal date")
    void getRenewalsForKey_Success() {
        RenewalHistory record = new RenewalHistory(
                sampleKey, LocalDate.now().minusDays(30), LocalDate.now().plusDays(365),
                sampleUser, "Initial renewal"
        );
        record.setId(101L);

        when(apiKeyService.getApiKeyEntityWithAuth(50L)).thenReturn(sampleKey);
        when(renewalHistoryRepository.findByApiKeyIdOrderByRenewalDateDesc(50L)).thenReturn(List.of(record));

        List<RenewalHistoryResponse> list = renewalService.getRenewalsForKey(50L);

        assertEquals(1, list.size());
        assertEquals(101L, list.get(0).getId());
        assertEquals("developer", list.get(0).getRenewedByUsername());
        assertEquals("Initial renewal", list.get(0).getNotes());
    }
}

