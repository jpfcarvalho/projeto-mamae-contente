package com.projeto.mamaecontente.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AuditService {

    private static final int DEFAULT_MAX_PER_ENTITY = 50;

    private final AuditQueryGateway enversGateway;
    private final AdminAuditEventRepository adminEventRepository;

    public AuditService(AuditQueryGateway enversGateway, AdminAuditEventRepository adminEventRepository) {
        this.enversGateway = enversGateway;
        this.adminEventRepository = adminEventRepository;
    }

    @Transactional(readOnly = true)
    public Page<AuditEntryDTO> listarAuditoria(String modulo, String acao, String busca, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);

        List<AuditEntryDTO> merged = new ArrayList<>();
        merged.addAll(enversGateway.findRecentEnversEntries(DEFAULT_MAX_PER_ENTITY));
        merged.addAll(adminEventRepository.findTop200ByOrderByOccurredAtDesc().stream()
                .map(this::toDto)
                .toList());

        String normalizedModulo = normalizeFilter(modulo);
        String normalizedAcao = normalizeFilter(acao);
        String normalizedBusca = busca != null ? busca.trim().toLowerCase(Locale.ROOT) : "";

        List<AuditEntryDTO> filtered = merged.stream()
                .filter(e -> normalizedModulo == null || "TODOS".equals(normalizedModulo)
                        || normalizedModulo.equalsIgnoreCase(e.modulo()))
                .filter(e -> normalizedAcao == null || "TODOS".equals(normalizedAcao)
                        || normalizedAcao.equalsIgnoreCase(e.acao()))
                .filter(e -> normalizedBusca.isEmpty() || matchesSearch(e, normalizedBusca))
                .sorted(Comparator.comparing(AuditEntryDTO::ocorridoEm, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int start = Math.min(safePage * safeSize, filtered.size());
        int end = Math.min(start + safeSize, filtered.size());
        return new PageImpl<>(filtered.subList(start, end), PageRequest.of(safePage, safeSize), filtered.size());
    }

    @Transactional
    public AdminAuditEvent registrarEventoAdmin(String action, String targetEntity, String targetId, String targetLabel, String details) {
        AuditRevisionListener.ActorInfo actor = AuditRevisionListener.resolveCurrentActor();
        AdminAuditEvent event = AdminAuditEvent.builder()
                .occurredAt(LocalDateTime.now())
                .actorUsername(actor.username())
                .actorName(actor.displayName())
                .actorSub(actor.subject())
                .action(action)
                .targetEntity(targetEntity)
                .targetId(targetId)
                .targetLabel(targetLabel)
                .details(details)
                .build();
        return adminEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public long contarAcoesHoje() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return enversGateway.countEnversRevisionsSince(startOfDay)
                + adminEventRepository.countByOccurredAtGreaterThanEqual(startOfDay);
    }

    private AuditEntryDTO toDto(AdminAuditEvent event) {
        return new AuditEntryDTO(
                "ADM-" + event.getId(),
                "ADMIN",
                mapAdminAction(event.getAction()),
                event.getTargetEntity(),
                event.getTargetId() != null ? event.getTargetId() : "-",
                event.getTargetLabel(),
                event.getDetails() != null ? event.getDetails() : event.getAction(),
                event.getActorUsername(),
                event.getActorName() != null ? event.getActorName() : event.getActorUsername(),
                event.getOccurredAt()
        );
    }

    private String mapAdminAction(String action) {
        if (action == null) return "EDITOU";
        return switch (action.toUpperCase(Locale.ROOT)) {
            case "REVOGOU_SESSAO", "REVOGOU" -> "REVOGOU";
            case "ALTEROU_PERFIL", "PERFIL" -> "PERFIL";
            case "CRIOU_USUARIO", "CRIOU" -> "CRIOU";
            case "EXCLUIU_USUARIO", "EXCLUIU" -> "EXCLUIU";
            default -> "EDITOU";
        };
    }

    private boolean matchesSearch(AuditEntryDTO entry, String term) {
        return contains(entry.titulo(), term)
                || contains(entry.resumoDiff(), term)
                || contains(entry.autorUsername(), term)
                || contains(entry.autorNome(), term)
                || contains(entry.entidade(), term)
                || contains(entry.entidadeId(), term);
    }

    private boolean contains(String field, String term) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(term);
    }

    private String normalizeFilter(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
