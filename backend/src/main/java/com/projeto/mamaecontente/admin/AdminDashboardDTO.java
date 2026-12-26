package com.projeto.mamaecontente.admin;

import com.projeto.mamaecontente.audit.AuditEntryDTO;

import java.util.List;

public record AdminDashboardDTO(
        int totalVoluntarias,
        int voluntariasAtivas,
        int onlineAgora,
        long acoesHoje,
        int contasInativas60Dias,
        List<AuditEntryDTO> atividadeRecente
) {}
