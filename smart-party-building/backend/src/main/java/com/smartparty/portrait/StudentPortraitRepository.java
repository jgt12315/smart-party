package com.smartparty.portrait;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentPortraitRepository extends JpaRepository<StudentPortrait, Long> {
    Optional<StudentPortrait> findByStudentNumberAndTerm(String studentNumber, String term);

    List<StudentPortrait> findByStudentNumberIn(Collection<String> studentNumbers);

    List<StudentPortrait> findByStudentNumberOrderByUpdatedAtDesc(String studentNumber);

    List<StudentPortrait> findByStudentNumberOrderByUpdatedAtAsc(String studentNumber);

    List<StudentPortrait> findByUserIdOrderByUpdatedAtDesc(Long userId);

    Page<StudentPortrait> findByStudentNumberContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByUpdatedAtDesc(String studentNumber, String name, Pageable pageable);

    Page<StudentPortrait> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}
