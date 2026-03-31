package com.smartparty.common;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface DistributedLockRepository extends JpaRepository<DistributedLockRecord, String> {
    @Modifying
    @Query("delete from DistributedLockRecord d where d.lockKey = :lockKey and d.expireTime <= :now")
    int deleteExpiredByKey(@Param("lockKey") String lockKey, @Param("now") LocalDateTime now);

    @Modifying
    @Query("delete from DistributedLockRecord d where d.lockKey = :lockKey and d.ownerToken = :ownerToken")
    int deleteByLockKeyAndOwnerToken(@Param("lockKey") String lockKey, @Param("ownerToken") String ownerToken);
}
