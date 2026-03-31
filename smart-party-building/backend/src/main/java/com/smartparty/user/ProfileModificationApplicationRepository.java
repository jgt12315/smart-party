package com.smartparty.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProfileModificationApplicationRepository extends JpaRepository<ProfileModificationApplication, Long> {
    Page<ProfileModificationApplication> findByUserIdOrderByApplyTimeDesc(Long userId, Pageable pageable);
    boolean existsByUserIdAndStatus(Long userId, String status);

    @Query("SELECT p FROM ProfileModificationApplication p WHERE p.status = :status ORDER BY p.reviewTime DESC")
    java.util.List<ProfileModificationApplication> findByStatusOrderByReviewTimeDesc(@Param("status") String status);

    @Query("SELECT p FROM ProfileModificationApplication p JOIN User u ON p.userId = u.id LEFT JOIN UserDetails d ON d.userId = u.id WHERE " +
           "(:name IS NULL OR u.name LIKE %:name%) AND " +
           "(:phone IS NULL OR d.phone LIKE %:phone%) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:startTime IS NULL OR p.applyTime >= :startTime) AND " +
           "(:endTime IS NULL OR p.applyTime <= :endTime) " +
           "ORDER BY p.applyTime DESC")
    Page<ProfileModificationApplication> searchApplications(
            @Param("name") String name,
            @Param("phone") String phone,
            @Param("status") String status,
            @Param("startTime") java.time.LocalDateTime startTime,
            @Param("endTime") java.time.LocalDateTime endTime,
            Pageable pageable);
}
