package com.smartparty.common;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "distributed_locks")
public class DistributedLockRecord {
    @Id
    @Column(name = "lock_key", nullable = false, length = 120)
    private String lockKey;

    @Column(name = "owner_token", nullable = false, length = 64)
    private String ownerToken;

    @Column(name = "expire_time", nullable = false)
    private LocalDateTime expireTime;

    public String getLockKey() {
        return lockKey;
    }

    public void setLockKey(String lockKey) {
        this.lockKey = lockKey;
    }

    public String getOwnerToken() {
        return ownerToken;
    }

    public void setOwnerToken(String ownerToken) {
        this.ownerToken = ownerToken;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }
}
