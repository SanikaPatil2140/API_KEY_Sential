package com.sentinel.repository;

import com.sentinel.entity.NotificationHistory;
import com.sentinel.entity.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NotificationHistoryRepository extends JpaRepository<NotificationHistory, Long> {
    List<NotificationHistory> findByApiKeyId(Long apiKeyId);
    List<NotificationHistory> findByApiKeyUserIdOrderBySentAtDesc(Long userId);

    boolean existsByApiKeyIdAndRecipientEmailAndNotificationTypeAndTargetExpirationDate(
        Long apiKeyId, String recipientEmail, NotificationType notificationType, LocalDate targetExpirationDate
    );
}

