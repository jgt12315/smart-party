package com.smartparty.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ProfileReviewMessageRepository extends JpaRepository<ProfileReviewMessage, Long> {
    List<ProfileReviewMessage> findTop20ByStatusInAndNextRetryTimeLessThanEqualOrderByCreateTimeAsc(List<String> statuses, LocalDateTime nextRetryTime);
}
