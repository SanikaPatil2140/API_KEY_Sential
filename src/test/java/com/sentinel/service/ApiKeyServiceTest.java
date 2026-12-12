package com.sentinel.service;

import com.sentinel.dto.ApiKeyRequest;
import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.exception.UnauthorizedAccessException;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.OrganizationMemberRepository;
import com.sentinel.repository.OrganizationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMemberRepository memberRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ApiKeyService apiKeyService;

    private User testUser;
    private User otherUser;

    @BeforeEach
    void setUp() {
        testUser = new User("tester", "tester@example.com", "pass", "Tester User", Role.ROLE_USER);
        testUser.setId(1L);

        otherUser = new User("intruder", "intruder@example.com", "pass", "Intruder User", Role.ROLE_USER);
        otherUser.setId(2L);
    }

    @Test
    @DisplayName("Should successfully create an API key with masked identifier and correct status")
    void createApiKey_Success() {
        when(authService.getCurrentAuthenticatedUser()).thenReturn(testUser);

        ApiKeyRequest request = new ApiKeyRequest(
                "OpenAI Whisper API",
                "OpenAI",
                "sk-proj-1234567890abcdef",
                Environment.PRODUCTION,
                LocalDate.now(),
                LocalDate.now().plusDays(45), // > 30 days -> ACTIVE
                "Voice transcription key",
                null
        );

        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(invocation -> {
            ApiKey key = invocation.getArgument(0);
            key.setId(101L);
            return key;
        });

        ApiKeyResponse response = apiKeyService.createApiKey(request);

        assertNotNull(response);
        assertEquals(101L, response.getId());
        assertEquals("OpenAI Whisper API", response.getApiName());
        assertEquals("OpenAI", response.getProviderName());
        // Verify key was masked and middle secret is concealed
        assertTrue(response.getMaskedKey().contains("••••"));
        assertEquals(Environment.PRODUCTION, response.getEnvironment());
        assertEquals(KeyStatus.ACTIVE, response.getStatus());
        assertEquals("bg-success", response.getStatusBadgeClass());

        verify(apiKeyRepository).save(any(ApiKey.class));
    }

    @Test
    @DisplayName("Should reject key creation if expiration date is before creation date")
    void createApiKey_InvalidDates_ThrowsException() {
        when(authService.getCurrentAuthenticatedUser()).thenReturn(testUser);

        ApiKeyRequest request = new ApiKeyRequest(
                "Invalid Key",
                "Google",
                "AIzaSy-invalid123456",
                Environment.DEVELOPMENT,
                LocalDate.now(),
                LocalDate.now().minusDays(5), // invalid expiration before creation
                null,
                null
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> apiKeyService.createApiKey(request)
        );

        assertTrue(ex.getMessage().contains("Expiration date cannot be earlier than creation date"));
        verify(apiKeyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should correctly compute all expiration statuses according to business rules")
    void calculateKeyStatus_Rules() {
        LocalDate today = LocalDate.now();

        // > 30 days -> ACTIVE
        assertEquals(KeyStatus.ACTIVE, apiKeyService.calculateKeyStatus(today.plusDays(40)));

        // 8 - 30 days -> EXPIRING_SOON
        assertEquals(KeyStatus.EXPIRING_SOON, apiKeyService.calculateKeyStatus(today.plusDays(15)));
        assertEquals(KeyStatus.EXPIRING_SOON, apiKeyService.calculateKeyStatus(today.plusDays(8)));

        // 4 - 7 days -> WARNING
        assertEquals(KeyStatus.WARNING, apiKeyService.calculateKeyStatus(today.plusDays(7)));
        assertEquals(KeyStatus.WARNING, apiKeyService.calculateKeyStatus(today.plusDays(4)));

        // 1 - 3 days -> CRITICAL
        assertEquals(KeyStatus.CRITICAL, apiKeyService.calculateKeyStatus(today.plusDays(3)));
        assertEquals(KeyStatus.CRITICAL, apiKeyService.calculateKeyStatus(today.plusDays(1)));

        // 0 or negative days -> EXPIRED
        assertEquals(KeyStatus.EXPIRED, apiKeyService.calculateKeyStatus(today));
        assertEquals(KeyStatus.EXPIRED, apiKeyService.calculateKeyStatus(today.minusDays(2)));
    }

    @Test
    @DisplayName("Should throw UnauthorizedAccessException when user attempts to access another user's key")
    void getApiKeyById_Unauthorized_ThrowsException() {
        ApiKey foreignKey = new ApiKey(
                otherUser,
                null,
                "Secret API",
                "Stripe",
                "rk_live_••••9999",
                Environment.PRODUCTION,
                LocalDate.now(),
                LocalDate.now().plusDays(20),
                null,
                KeyStatus.EXPIRING_SOON
        );
        foreignKey.setId(999L);

        when(apiKeyRepository.findById(999L)).thenReturn(Optional.of(foreignKey));
        when(authService.getCurrentAuthenticatedUser()).thenReturn(testUser);

        assertThrows(
                UnauthorizedAccessException.class,
                () -> apiKeyService.getApiKeyById(999L)
        );
    }

    @Test
    @DisplayName("Should successfully delete an owned API key")
    void deleteApiKey_Success() {
        ApiKey ownedKey = new ApiKey(
                testUser,
                null,
                "Stripe Webhook Key",
                "Stripe",
                "whsec_••••1111",
                Environment.DEVELOPMENT,
                LocalDate.now(),
                LocalDate.now().plusDays(60),
                null,
                KeyStatus.ACTIVE
        );
        ownedKey.setId(55L);

        when(apiKeyRepository.findById(55L)).thenReturn(Optional.of(ownedKey));
        when(authService.getCurrentAuthenticatedUser()).thenReturn(testUser);

        apiKeyService.deleteApiKey(55L);

        verify(apiKeyRepository).delete(ownedKey);
    }
}

