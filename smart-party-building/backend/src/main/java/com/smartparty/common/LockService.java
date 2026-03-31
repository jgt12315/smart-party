package com.smartparty.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LockService {
    private final DistributedLockRepository repository;
    private final ConcurrentHashMap<String, String> lockTokens = new ConcurrentHashMap<>();

    public LockService(DistributedLockRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public boolean tryLock(String key) {
        LocalDateTime now = LocalDateTime.now();
        repository.deleteExpiredByKey(key, now);
        DistributedLockRecord record = new DistributedLockRecord();
        record.setLockKey(key);
        record.setOwnerToken(UUID.randomUUID().toString().replace("-", ""));
        record.setExpireTime(now.plusSeconds(30));
        try {
            repository.saveAndFlush(record);
            lockTokens.put(key, record.getOwnerToken());
            return true;
        } catch (DataIntegrityViolationException ex) {
            return false;
        }
    }

    @Transactional
    public void unlock(String key) {
        String token = lockTokens.remove(key);
        if (token == null) {
            return;
        }
        repository.deleteByLockKeyAndOwnerToken(key, token);
    }
}
