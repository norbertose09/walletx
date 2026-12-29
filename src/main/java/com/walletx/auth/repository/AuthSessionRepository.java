package com.walletx.auth.repository;

import com.walletx.auth.entity.AuthSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM AuthSession s WHERE s.id = :sessionId")
    Optional<AuthSession> findByIdForUpdate(
            @Param("sessionId") UUID sessionId
    );
    List<AuthSession> findAllByUser_IdAndRevokedAtIsNull(UUID userId);

    boolean existsByIdAndRevokedAtIsNullAndExpiresAtAfter(
            UUID id,
            OffsetDateTime now
    );

    @Modifying
    @Query ("""
    UPDATE AuthSession s
    SET s.revokedAt = :now
    WHERE s.user.id = :userId
    AND s.revokedAt IS NULL
    """
    )

    int revokeAllByUserId(
            @Param("userId") UUID userId,
            @Param("now") OffsetDateTime now
    );
}

