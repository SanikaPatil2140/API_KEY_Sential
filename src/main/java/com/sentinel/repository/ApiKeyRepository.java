package com.sentinel.repository;

import com.sentinel.entity.ApiKey;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    List<ApiKey> findByUserId(Long userId);

    List<ApiKey> findByUserId(Long userId, Sort sort);

    Optional<ApiKey> findByIdAndUserId(Long id, Long userId);

    List<ApiKey> findByOrganizationId(Long organizationId);

    List<ApiKey> findByUserIdAndStatus(Long userId, KeyStatus status);

    List<ApiKey> findByUserIdAndEnvironment(Long userId, Environment environment);

    @Query("SELECT k FROM ApiKey k WHERE k.user.id = :userId " +
           "AND (:query IS NULL OR :query = '' OR LOWER(k.apiName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(k.providerName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(k.description) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "AND (:env IS NULL OR k.environment = :env) " +
           "AND (:status IS NULL OR k.status = :status)")
    List<ApiKey> filterUserKeys(
            @Param("userId") Long userId,
            @Param("query") String query,
            @Param("env") Environment env,
            @Param("status") KeyStatus status,
            Sort sort
    );

    @Query("SELECT k FROM ApiKey k WHERE k.user.id = :userId AND k.status <> 'EXPIRED' AND k.expirationDate <= :targetDate")
    List<ApiKey> findExpiringUserKeys(@Param("userId") Long userId, @Param("targetDate") LocalDate targetDate);

    @Query("SELECT k FROM ApiKey k WHERE k.user.id = :userId AND (k.status = 'EXPIRED' OR k.expirationDate < :today)")
    List<ApiKey> findExpiredUserKeys(@Param("userId") Long userId, @Param("today") LocalDate today);

    @Query("SELECT k FROM ApiKey k WHERE k.status <> 'EXPIRED'")
    List<ApiKey> findAllActiveOrExpiringKeys();
}
