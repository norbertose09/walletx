package com.walletx.auth.entity;


import com.walletx.user.entity.User;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "auth_sessions")
public class AuthSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @Column(name = "last_used_at")
    private OffsetDateTime lastUsedAt;

    @Column(name = "revoked_at")
    private OffsetDateTime revokedAt;

    public AuthSession(){

    }

    @PrePersist
    protected void onCreate(){
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getExpiresAt(){
        return expiresAt;
    }

    public void setExpiresAt(OffsetDateTime expiresAt){
        this.expiresAt = expiresAt;
    }

    public OffsetDateTime getLastUsedAt(){
        return lastUsedAt;
    }

    public void setLastUsedAt(OffsetDateTime lastUsedAt){
        this.lastUsedAt = lastUsedAt;
    }

    public OffsetDateTime getRevokedAt(){
        return revokedAt;
    }

    public void setRevokedAt(OffsetDateTime revokedAt){
        this.revokedAt = revokedAt;
    }

}