package com.walletx.wallet.entity;

import com.walletx.user.entity.User;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "balance_minor", nullable = false)
    private Long balanceMinor = 0L;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public Wallet(){
    }

    @PrePersist
    protected void onCreate(){
        createdAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public User getUser(){
        return user;
    }

    public void setUser(User user){
        this.user = user;
    }

    public String getCurrency(){
        return currency;
    }

    public void setCurrency(String currency){
        this.currency = currency;
    }

    public Long getBalanceMinor(){
        return balanceMinor;
    }

    public void setBalanceMinor(Long balanceMinor){
        this.balanceMinor = balanceMinor;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
