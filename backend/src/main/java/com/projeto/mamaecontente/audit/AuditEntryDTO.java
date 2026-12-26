package com.projeto.mamaecontente.audit;

import java.time.LocalDateTime;

public record AuditEntryDTO(
        String id,
        String modulo,
        String acao,
        String entidade,
        String entidadeId,
        String titulo,
        String resumoDiff,
        String autorUsername,
        String autorNome,
        LocalDateTime ocorridoEm
) {}
