package com.projeto.mamaecontente.audit;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditQueryGateway {
    List<AuditEntryDTO> findRecentEnversEntries(int maxPerEntity);
    long countEnversRevisionsSince(LocalDateTime since);
}
