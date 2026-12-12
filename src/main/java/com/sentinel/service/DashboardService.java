package com.sentinel.service;

import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.dto.DashboardSummaryResponse;
import com.sentinel.dto.NotificationHistoryResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.NotificationHistory;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.NotificationHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ApiKeyRepository apiKeyRepository;
    private final NotificationHistoryRepository historyRepository;
    private final ApiKeyService apiKeyService;
    private final AuthService authService;

    public DashboardService(ApiKeyRepository apiKeyRepository,
                            NotificationHistoryRepository historyRepository,
                            ApiKeyService apiKeyService,
                            AuthService authService) {
        this.apiKeyRepository = apiKeyRepository;
        this.historyRepository = historyRepository;
        this.apiKeyService = apiKeyService;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<ApiKey> userKeys = apiKeyRepository.findByUserId(currentUser.getId());

        long totalKeys = userKeys.size();
        long activeKeys = 0;
        long expiringSoonKeys = 0;
        long warningKeys = 0;
        long criticalKeys = 0;
        long expiredKeys = 0;

        Map<String, Long> providerDistribution = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Map<String, Long> envDistribution = new LinkedHashMap<>();

        List<ApiKeyResponse> responseList = new ArrayList<>();

        for (ApiKey key : userKeys) {
            ApiKeyResponse response = apiKeyService.mapToResponse(key);
            responseList.add(response);

            KeyStatus liveStatus = response.getStatus();
            switch (liveStatus) {
                case ACTIVE -> activeKeys++;
                case EXPIRING_SOON -> expiringSoonKeys++;
                case WARNING -> warningKeys++;
                case CRITICAL -> criticalKeys++;
                case EXPIRED -> expiredKeys++;
            }

            // Aggregate provider distribution
            String provider = key.getProviderName() != null ? key.getProviderName().trim() : "Other";
            providerDistribution.put(provider, providerDistribution.getOrDefault(provider, 0L) + 1);

            // Aggregate environment distribution
            String env = key.getEnvironment() != null ? key.getEnvironment().name() : "DEVELOPMENT";
            envDistribution.put(env, envDistribution.getOrDefault(env, 0L) + 1);
        }

        // Top upcoming expiring keys (keys expiring soon, warning, or critical), ordered by days remaining ASC
        List<ApiKeyResponse> upcomingExpiring = responseList.stream()
                .filter(k -> k.getStatus() == KeyStatus.CRITICAL ||
                             k.getStatus() == KeyStatus.WARNING ||
                             k.getStatus() == KeyStatus.EXPIRING_SOON)
                .sorted(Comparator.comparingLong(ApiKeyResponse::getDaysRemaining))
                .limit(5)
                .collect(Collectors.toList());

        // Top 5 recent notifications
        List<NotificationHistory> recentHistories = historyRepository.findByApiKeyUserIdOrderBySentAtDesc(currentUser.getId());
        List<NotificationHistoryResponse> recentNotifications = recentHistories.stream()
                .limit(5)
                .map(h -> new NotificationHistoryResponse(
                        h.getId(),
                        h.getApiKey().getId(),
                        h.getApiKey().getApiName(),
                        h.getApiKey().getProviderName(),
                        h.getApiKey().getMaskedKey(),
                        h.getRecipientEmail(),
                        h.getNotificationType(),
                        h.getNotificationType().name(),
                        h.getTargetExpirationDate(),
                        h.getStatus(),
                        h.getErrorMessage(),
                        h.getSentAt()
                ))
                .collect(Collectors.toList());

        return new DashboardSummaryResponse(
                totalKeys,
                activeKeys,
                expiringSoonKeys,
                warningKeys,
                criticalKeys,
                expiredKeys,
                upcomingExpiring,
                providerDistribution,
                envDistribution,
                recentNotifications
        );
    }
}

