package com.smartparty.growth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GrowthRecordRepository extends JpaRepository<GrowthRecord, Long> {
    List<GrowthRecord> findByUserIdOrderByYearAsc(Long userId);
    Optional<GrowthRecord> findByUserIdAndYear(Long userId, Integer year);
}
