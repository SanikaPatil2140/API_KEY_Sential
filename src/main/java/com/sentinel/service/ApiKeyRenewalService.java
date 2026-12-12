package com.sentinel.service;

import com.sentinel.dto.ApiKeyRenewalRequest;
import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.dto.RenewalHistoryResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.RenewalHistory;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.RenewalHistoryRepository;
import com.sentinel.util.KeyMaskingUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApiKeyRenewalService {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyRenewalService.class);

    private final ApiKeyRepository apiKeyRepository;
    private final RenewalHistoryRepository renewalHistoryRepository;
    private final ApiKeyService apiKeyService;
    private final AuthService authService;

    public ApiKeyRenewalService(ApiKeyRepository apiKeyRepository,
                                RenewalHistoryRepository renewalHistoryRepository,
                                ApiKeyService apiKeyService,
                                AuthService authService) {
        this.apiKeyRepository = apiKeyRepository;
        this.renewalHistoryRepository = renewalHistoryRepository;
        this.apiKeyService = apiKeyService;
        this.authService = authService;
    }

    /**
     * Renews an API key: updates expiration date, recalculates status,
     * audits the transaction in RenewalHistory, and starts a fresh notification cycle.
     */
    @Transactional
    public ApiKeyResponse renewApiKey(Long keyId, ApiKeyRenewalRequest request) {
        ApiKey apiKey = apiKeyService.getApiKeyEntityWithAuth(keyId);
        User currentUser = authService.getCurrentAuthenticatedUser();

        LocalDate previousExpirationDate = apiKey.getExpirationDate();
        LocalDate newExpirationDate = request.getNewExpirationDate();

        if (!newExpirationDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("New expiration date must be in the future (after today)");
        }

        log.info("Renewing API Key #{} ('{}'): previous expiry = {}, new expiry = {} (Renewed by: {})",
                apiKey.getId(), apiKey.getApiName(), previousExpirationDate, newExpirationDate, currentUser.getUsername());

        // Update expiration date
        apiKey.setExpirationDate(newExpirationDate);

        // Optionally update masked key if secret was rotated during renewal
        if (request.getNewKeyIdentifier() != null && !request.getNewKeyIdentifier().isBlank()) {
            apiKey.setMaskedKey(KeyMaskingUtil.maskKey(request.getNewKeyIdentifier()));
        }

        // Recalculate live status immediately (e.g. from EXPIRED/CRITICAL back to ACTIVE)
        KeyStatus newStatus = apiKeyService.calculateKeyStatus(newExpirationDate);
        apiKey.setStatus(newStatus);

        ApiKey updatedKey = apiKeyRepository.save(apiKey);

        // Record audit trail in renewal_history
        RenewalHistory auditRecord = new RenewalHistory(
                updatedKey,
                previousExpirationDate,
                newExpirationDate,
                currentUser,
                request.getNotes() != null ? request.getNotes().trim() : "Standard expiration date extension"
        );
        renewalHistoryRepository.save(auditRecord);

        log.info("API Key #{} successfully renewed. Status updated to: {}. New reminder cycle initiated.",
                keyId, newStatus);

        return apiKeyService.mapToResponse(updatedKey);
    }

    @Transactional(readOnly = true)
    public List<RenewalHistoryResponse> getRenewalsForKey(Long keyId) {
        apiKeyService.getApiKeyEntityWithAuth(keyId); // enforces ownership/auth
        List<RenewalHistory> list = renewalHistoryRepository.findByApiKeyIdOrderByRenewalDateDesc(keyId);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RenewalHistoryResponse> getAllUserRenewals() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<RenewalHistory> list = renewalHistoryRepository.findByApiKeyUserIdOrderByRenewalDateDesc(currentUser.getId());
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private RenewalHistoryResponse mapToResponse(RenewalHistory h) {
        return new RenewalHistoryResponse(
                h.getId(),
                h.getApiKey().getId(),
                h.getApiKey().getApiName(),
                h.getApiKey().getProviderName(),
                h.getPreviousExpirationDate(),
                h.getNewExpirationDate(),
                h.getRenewedByUser().getId(),
                h.getRenewedByUser().getUsername(),
                h.getRenewedByUser().getFullName(),
                h.getRenewalDate(),
                h.getNotes()
        );
    }
}

