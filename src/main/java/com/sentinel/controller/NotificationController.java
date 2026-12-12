package com.sentinel.controller;

import com.sentinel.dto.NotificationHistoryResponse;
import com.sentinel.dto.NotificationPrefRequest;
import com.sentinel.dto.NotificationPrefResponse;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.NotificationHistory;
import com.sentinel.entity.NotificationPreference;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.repository.NotificationHistoryRepository;
import com.sentinel.repository.NotificationPreferenceRepository;
import com.sentinel.service.AuthService;
import com.sentinel.service.EmailNotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationHistoryRepository historyRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final AuthService authService;
    private final EmailNotificationService emailNotificationService;

    public NotificationController(NotificationHistoryRepository historyRepository,
                                  NotificationPreferenceRepository preferenceRepository,
                                  AuthService authService,
                                  EmailNotificationService emailNotificationService) {
        this.historyRepository = historyRepository;
        this.preferenceRepository = preferenceRepository;
        this.authService = authService;
        this.emailNotificationService = emailNotificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationHistoryResponse>> getNotificationHistory() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<NotificationHistory> histories = historyRepository.findByApiKeyUserIdOrderBySentAtDesc(currentUser.getId());

        List<NotificationHistoryResponse> response = histories.stream()
                .map(this::mapToHistoryResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/preferences")
    public ResponseEntity<NotificationPrefResponse> getPreferences() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        NotificationPreference pref = preferenceRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> preferenceRepository.save(new NotificationPreference(currentUser)));

        return ResponseEntity.ok(mapToPrefResponse(pref));
    }

    @PutMapping("/preferences")
    public ResponseEntity<NotificationPrefResponse> updatePreferences(
            @Valid @RequestBody NotificationPrefRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        NotificationPreference pref = preferenceRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> new NotificationPreference(currentUser));

        pref.setNotify30Days(request.getNotify30Days());
        pref.setNotify15Days(request.getNotify15Days());
        pref.setNotify7Days(request.getNotify7Days());
        pref.setNotify3Days(request.getNotify3Days());
        pref.setNotify1Day(request.getNotify1Day());
        pref.setNotifyOnExpiry(request.getNotifyOnExpiry());
        pref.setEmailChannel(request.getEmailChannel());

        NotificationPreference saved = preferenceRepository.save(pref);
        return ResponseEntity.ok(mapToPrefResponse(saved));
    }

    @PostMapping("/test-email")
    public ResponseEntity<Map<String, Object>> sendTestEmail() {
        User currentUser = authService.getCurrentAuthenticatedUser();

        // Create an ephemeral mock API key for testing email dispatch
        ApiKey testKey = new ApiKey(
                currentUser, null, "Test Verification Key", "Sentinel Mailer",
                "test-••••••••1234", Environment.TESTING, LocalDate.now(),
                LocalDate.now().plusDays(7), "Diagnostic verification email", KeyStatus.WARNING
        );
        testKey.setId(0L);

        try {
            emailNotificationService.sendExpirationReminderEmail(
                    currentUser.getEmail(), testKey, 7, "Diagnostic Test Notice"
            );
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Test alert email was sent to " + currentUser.getEmail()
            ));
        } catch (Exception ex) {
            return ResponseEntity.ok(Map.of(
                    "success", false,
                    "message", "Email attempt failed: " + ex.getMessage()
            ));
        }
    }

    private NotificationHistoryResponse mapToHistoryResponse(NotificationHistory h) {
        String milestoneDisplay = switch (h.getNotificationType()) {
            case DAYS_30 -> "30 Days Before";
            case DAYS_15 -> "15 Days Before";
            case DAYS_7 -> "7 Days Before";
            case DAYS_3 -> "3 Days Before";
            case DAYS_1 -> "1 Day Before";
            case EXPIRED -> "On Expiration Date";
        };

        return new NotificationHistoryResponse(
                h.getId(),
                h.getApiKey().getId(),
                h.getApiKey().getApiName(),
                h.getApiKey().getProviderName(),
                h.getApiKey().getMaskedKey(),
                h.getRecipientEmail(),
                h.getNotificationType(),
                milestoneDisplay,
                h.getTargetExpirationDate(),
                h.getStatus(),
                h.getErrorMessage(),
                h.getSentAt()
        );
    }

    private NotificationPrefResponse mapToPrefResponse(NotificationPreference p) {
        return new NotificationPrefResponse(
                p.getId(),
                p.getUser().getId(),
                p.isNotify30Days(),
                p.isNotify15Days(),
                p.isNotify7Days(),
                p.isNotify3Days(),
                p.isNotify1Day(),
                p.isNotifyOnExpiry(),
                p.isEmailChannel(),
                p.getUpdatedAt()
        );
    }
}

