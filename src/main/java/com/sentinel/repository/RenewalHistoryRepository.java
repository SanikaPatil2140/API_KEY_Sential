package com.sentinel.repository;

import com.sentinel.entity.RenewalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RenewalHistoryRepository extends JpaRepository<RenewalHistory, Long> {
    List<RenewalHistory> findByApiKeyIdOrderByRenewalDateDesc(Long apiKeyId);
    List<RenewalHistory> findByApiKeyUserIdOrderByRenewalDateDesc(Long userId);
}

