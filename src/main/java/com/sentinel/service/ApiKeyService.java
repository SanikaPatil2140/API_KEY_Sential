package com.sentinel.service;

import com.sentinel.dto.ApiKeyRequest;
import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.Organization;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.exception.ResourceNotFoundException;
import com.sentinel.exception.UnauthorizedAccessException;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.OrganizationMemberRepository;
import com.sentinel.repository.OrganizationRepository;
import com.sentinel.util.KeyMaskingUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final AuthService authService;

    public ApiKeyService(ApiKeyRepository apiKeyRepository,
                         OrganizationRepository organizationRepository,
                         OrganizationMemberRepository memberRepository,
                         AuthService authService) {
        this.apiKeyRepository = apiKeyRepository;
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.authService = authService;
    }

    /**
     * Dynamically calculates remaining days between today and expiration date.
     */
    public long calculateRemainingDays(LocalDate expirationDate) {
        if (expirationDate == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    /**
     * Determines status enum according to the business rules:
     * - > 30 days: Active
     * - 8–30 days: Expiring Soon
     * - 4–7 days: Warning
     * - 1–3 days: Critical
     * - <= 0 days: Expired
     */
    public KeyStatus calculateKeyStatus(LocalDate expirationDate) {
        long days = calculateRemainingDays(expirationDate);
        if (days < 0) {
            return KeyStatus.EXPIRED;
        } else if (days == 0) {
            return KeyStatus.EXPIRED;
        } else if (days <= 3) {
            return KeyStatus.CRITICAL;
        } else if (days <= 7) {
            return KeyStatus.WARNING;
        } else if (days <= 30) {
            return KeyStatus.EXPIRING_SOON;
        } else {
            return KeyStatus.ACTIVE;
        }
    }

    /**
     * Determines Bootstrap badge class corresponding to status.
     */
    public String getStatusBadgeClass(KeyStatus status) {
        return switch (status) {
            case ACTIVE -> "bg-success";
            case EXPIRING_SOON -> "bg-info text-dark";
            case WARNING -> "bg-warning text-dark";
            case CRITICAL -> "bg-danger";
            case EXPIRED -> "bg-secondary";
        };
    }

    @Transactional
    public ApiKeyResponse createApiKey(ApiKeyRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();

        if (request.getExpirationDate().isBefore(request.getCreationDate())) {
            throw new IllegalArgumentException("Expiration date cannot be earlier than creation date");
        }

        Organization org = null;
        if (request.getOrganizationId() != null) {
            org = organizationRepository.findById(request.getOrganizationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Organization not found with ID: " + request.getOrganizationId()));

            boolean isMember = memberRepository.existsByOrganizationIdAndUserId(org.getId(), currentUser.getId());
            boolean isCreator = Objects.equals(org.getCreatedBy().getId(), currentUser.getId());
            if (!isMember && !isCreator) {
                throw new UnauthorizedAccessException("You are not authorized to assign keys to organization: " + org.getName());
            }
        }

        String maskedKey = KeyMaskingUtil.maskKey(request.getKeyIdentifier());
        KeyStatus initialStatus = calculateKeyStatus(request.getExpirationDate());

        ApiKey apiKey = new ApiKey(
                currentUser,
                org,
                request.getApiName().trim(),
                request.getProviderName().trim(),
                maskedKey,
                request.getEnvironment(),
                request.getCreationDate(),
                request.getExpirationDate(),
                request.getDescription() != null ? request.getDescription().trim() : null,
                initialStatus
        );

        ApiKey saved = apiKeyRepository.save(apiKey);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> getUserApiKeys(String query, Environment env, KeyStatus status, String sortBy, String sortDir) {
        User currentUser = authService.getCurrentAuthenticatedUser();

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortProperty = (sortBy != null && !sortBy.isBlank()) ? sortBy : "expirationDate";
        Sort sort = Sort.by(direction, sortProperty);

        List<ApiKey> keys = apiKeyRepository.filterUserKeys(currentUser.getId(), query, env, status, sort);

        return keys.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ApiKeyResponse getApiKeyById(Long id) {
        ApiKey apiKey = getApiKeyEntityWithAuth(id);
        return mapToResponse(apiKey);
    }

    @Transactional
    public ApiKeyResponse updateApiKey(Long id, ApiKeyRequest request) {
        ApiKey apiKey = getApiKeyEntityWithAuth(id);

        if (request.getExpirationDate().isBefore(request.getCreationDate())) {
            throw new IllegalArgumentException("Expiration date cannot be earlier than creation date");
        }

        apiKey.setApiName(request.getApiName().trim());
        apiKey.setProviderName(request.getProviderName().trim());
        if (request.getKeyIdentifier() != null && !request.getKeyIdentifier().isBlank()) {
            apiKey.setMaskedKey(KeyMaskingUtil.maskKey(request.getKeyIdentifier()));
        }
        apiKey.setEnvironment(request.getEnvironment());
        apiKey.setCreationDate(request.getCreationDate());
        apiKey.setExpirationDate(request.getExpirationDate());
        apiKey.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);

        // Recalculate status dynamically
        KeyStatus updatedStatus = calculateKeyStatus(request.getExpirationDate());
        apiKey.setStatus(updatedStatus);

        ApiKey updated = apiKeyRepository.save(apiKey);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteApiKey(Long id) {
        ApiKey apiKey = getApiKeyEntityWithAuth(id);
        apiKeyRepository.delete(apiKey);
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> getExpiringKeys(int daysThreshold) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        LocalDate targetDate = LocalDate.now().plusDays(daysThreshold);

        List<ApiKey> keys = apiKeyRepository.findExpiringUserKeys(currentUser.getId(), targetDate);
        return keys.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> getExpiredKeys() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<ApiKey> keys = apiKeyRepository.findExpiredUserKeys(currentUser.getId(), LocalDate.now());
        return keys.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Checks if user has permission to view or manipulate this key.
     */
    public ApiKey getApiKeyEntityWithAuth(Long id) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("API Key not found with ID: " + id));

        User currentUser = authService.getCurrentAuthenticatedUser();
        boolean isOwner = Objects.equals(apiKey.getUser().getId(), currentUser.getId());

        boolean isOrgMember = false;
        if (apiKey.getOrganization() != null) {
            isOrgMember = memberRepository.existsByOrganizationIdAndUserId(
                    apiKey.getOrganization().getId(), currentUser.getId()
            );
        }

        if (!isOwner && !isOrgMember) {
            throw new UnauthorizedAccessException("You do not have permission to access API Key #" + id);
        }

        return apiKey;
    }

    public ApiKeyResponse mapToResponse(ApiKey key) {
        long remainingDays = calculateRemainingDays(key.getExpirationDate());
        KeyStatus liveStatus = calculateKeyStatus(key.getExpirationDate());
        String badge = getStatusBadgeClass(liveStatus);

        return new ApiKeyResponse(
                key.getId(),
                key.getApiName(),
                key.getProviderName(),
                key.getMaskedKey(),
                key.getEnvironment(),
                key.getCreationDate(),
                key.getExpirationDate(),
                key.getDescription(),
                liveStatus,
                remainingDays,
                badge,
                key.getOrganization() != null ? key.getOrganization().getId() : null,
                key.getOrganization() != null ? key.getOrganization().getName() : null,
                key.getUser().getId(),
                key.getUser().getUsername(),
                key.getCreatedAt(),
                key.getUpdatedAt()
        );
    }
}

