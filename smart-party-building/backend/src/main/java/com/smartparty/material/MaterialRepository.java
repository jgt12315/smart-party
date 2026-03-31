package com.smartparty.material;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByUsername(String username);
    List<Material> findByStatus(String status);
    List<Material> findByUserId(Long userId);
}
