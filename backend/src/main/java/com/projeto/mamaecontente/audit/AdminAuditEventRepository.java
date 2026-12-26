package com.projeto.mamaecontente.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AdminAuditEventRepository extends JpaRepository<AdminAuditEvent, Long> {
    List<AdminAuditEvent> findTop200ByOrderByOccurredAtDesc();
    long countByOccurredAtGreaterThanEqual(LocalDateTime startOfDay);
}
