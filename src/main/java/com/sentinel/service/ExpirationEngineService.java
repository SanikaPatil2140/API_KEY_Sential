package com.sentinel.service;

import com.sentinel.dto.ExpirationScanResult;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.repository.ApiKeyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ExpirationEngineService {

    private static final Logger log = LoggerFactory.getLogger(ExpirationEngineService.class);

    private final ApiKeyRepository apiKeyRepository;

    public ExpirationEngineService(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    public long calculateDaysRemaining(LocalDate expirationDate) {
        if (expirationDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    public KeyStatus evaluateStatus(LocalDate expirationDate) {
        long days = calculateDaysRemaining(expirationDate);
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

    @Transactional
    public ExpirationScanResult checkAndUpdateAllKeyStatuses() {
        log.info("Starting expiration engine batch scan...");
        List<ApiKey> allKeys = apiKeyRepository.findAll();

        int totalScanned = allKeys.size();
        int updatedCount = 0;
        int activeCount = 0;
        int expiringSoonCount = 0;
        int warningCount = 0;
        int criticalCount = 0;
        int expiredCount = 0;

        for (ApiKey key : allKeys) {
            KeyStatus currentDbStatus = key.getStatus();
            KeyStatus liveCalculatedStatus = evaluateStatus(key.getExpirationDate());

            switch (liveCalculatedStatus) {
                case ACTIVE -> activeCount++;
                case EXPIRING_SOON -> expiringSoonCount++;
                case WARNING -> warningCount++;
                case CRITICAL -> criticalCount++;
                case EXPIRED -> expiredCount++;
            }

            if (currentDbStatus != liveCalculatedStatus) {
                log.info("API Key #{} ('{}') status transition: {} -> {} (Expires on: {})",
                        key.getId(), key.getApiName(), currentDbStatus, liveCalculatedStatus, key.getExpirationDate());
                key.setStatus(liveCalculatedStatus);
                apiKeyRepository.save(key);
                updatedCount++;
            }
        }

        String summary = String.format("Scan completed. Scanned: %d, Transitions Updated: %d, Active: %d, Expiring Soon: %d, Warning: %d, Critical: %d, Expired: %d",
                totalScanned, updatedCount, activeCount, expiringSoonCount, warningCount, criticalCount, expiredCount);
        log.info(summary);

        return new ExpirationScanResult(
                totalScanned,
                updatedCount,
                activeCount,
                expiringSoonCount,
                warningCount,
                criticalCount,
                expiredCount,
                summary
        );
    }
}

