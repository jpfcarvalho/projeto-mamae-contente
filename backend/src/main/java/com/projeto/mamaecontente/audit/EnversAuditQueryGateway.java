package com.projeto.mamaecontente.audit;

import com.projeto.mamaecontente.model.Artesanato;
import com.projeto.mamaecontente.model.DoacaoFinanceira;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.Venda;
import com.projeto.mamaecontente.ong.gestante.Gestante;
import com.projeto.mamaecontente.ong.kit.Kit;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Component
public class EnversAuditQueryGateway implements AuditQueryGateway {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<AuditEntryDTO> findRecentEnversEntries(int maxPerEntity) {
        AuditReader reader = AuditReaderFactory.get(entityManager);
        List<AuditEntryDTO> results = new ArrayList<>();

        results.addAll(readEntityRevisions(reader, Venda.class, "VENDAS", "Venda", maxPerEntity));
        results.addAll(readEntityRevisions(reader, EventoBazar.class, "VENDAS", "EventoBazar", maxPerEntity));
        results.addAll(readEntityRevisions(reader, DoacaoFinanceira.class, "VENDAS", "DoacaoFinanceira", maxPerEntity));
        results.addAll(readEntityRevisions(reader, Artesanato.class, "ESTOQUE", "Artesanato", maxPerEntity));
        results.addAll(readEntityRevisions(reader, ItemDoacao.class, "ONG", "ItemDoacao", maxPerEntity));
        results.addAll(readEntityRevisions(reader, Gestante.class, "ONG", "Gestante", maxPerEntity));
        results.addAll(readEntityRevisions(reader, Kit.class, "ONG", "Kit", maxPerEntity));

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public long countEnversRevisionsSince(LocalDateTime since) {
        long sinceEpochMs = since.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Long count = entityManager.createQuery(
                "SELECT COUNT(r) FROM AuditRevisionEntity r WHERE r.revtstmp >= :since", Long.class)
                .setParameter("since", sinceEpochMs)
                .getSingleResult();
        return count != null ? count : 0L;
    }

    @SuppressWarnings("unchecked")
    private <T> List<AuditEntryDTO> readEntityRevisions(
            AuditReader reader,
            Class<T> entityClass,
            String modulo,
            String entityLabel,
            int maxResults) {

        List<Object[]> rows = reader.createQuery()
                .forRevisionsOfEntity(entityClass, false, true)
                .addOrder(AuditEntity.revisionNumber().desc())
                .setMaxResults(maxResults)
                .getResultList();

        // Build chronological previous-state lookup per entity ID for friendly diffs
        Map<String, T> nextOlderState = new HashMap<>();
        List<AuditEntryDTO> entries = new ArrayList<>(rows.size());

        // Rows are ordered DESC; iterate from oldest to newest to compute diffs
        for (int i = rows.size() - 1; i >= 0; i--) {
            Object[] row = rows.get(i);
            T entity = (T) row[0];
            AuditRevisionEntity rev = (AuditRevisionEntity) row[1];
            RevisionType revType = (RevisionType) row[2];

            String entityId = extractId(entity);
            T previous = nextOlderState.get(entityId);
            nextOlderState.put(entityId, entity);

            LocalDateTime occurredAt = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(rev.getRevtstmp()), ZoneId.systemDefault());

            entries.add(new AuditEntryDTO(
                    "ENV-" + rev.getRev() + "-" + entityLabel.toUpperCase(Locale.ROOT) + "-" + entityId,
                    modulo,
                    mapRevisionType(revType),
                    entityLabel,
                    entityId,
                    buildTitle(entity, entityId),
                    buildSummary(entity, previous, revType),
                    rev.getActorUsername() != null ? rev.getActorUsername() : "sistema",
                    rev.getActorName() != null ? rev.getActorName() : "Sistema",
                    occurredAt
            ));
        }

        Collections.reverse(entries);
        return entries;
    }

    static String mapRevisionType(RevisionType type) {
        if (type == null) return "EDITOU";
        return switch (type) {
            case ADD -> "CRIOU";
            case MOD -> "EDITOU";
            case DEL -> "EXCLUIU";
        };
    }

    static String extractId(Object entity) {
        if (entity instanceof Venda v && v.getId() != null) return v.getId().toString();
        if (entity instanceof EventoBazar e && e.getId() != null) return e.getId().toString();
        if (entity instanceof DoacaoFinanceira d && d.getId() != null) return d.getId().toString();
        if (entity instanceof Artesanato a && a.getId() != null) return a.getId().toString();
        if (entity instanceof ItemDoacao i && i.getId() != null) return i.getId().toString();
        if (entity instanceof Gestante g && g.getId() != null) return g.getId().toString();
        if (entity instanceof Kit k && k.getId() != null) return k.getId().toString();
        return "?";
    }

    static String buildTitle(Object entity, String id) {
        if (entity instanceof Venda) return "Venda #" + id;
        if (entity instanceof EventoBazar e) return "Bazar: " + safe(e.getNome(), "#" + id);
        if (entity instanceof DoacaoFinanceira d) return "Doação Fin. #" + id + (d.getNomeDoador() != null ? " (" + d.getNomeDoador() + ")" : "");
        if (entity instanceof Artesanato a) return "Artesanato: " + safe(a.getNome(), "#" + id);
        if (entity instanceof ItemDoacao i) return "Item Doação: " + safe(i.getNome(), "#" + id);
        if (entity instanceof Gestante g) return "Gestante: " + safe(g.getNome(), "#" + id);
        if (entity instanceof Kit k) return "Kit #" + id + (k.getNomeBebe() != null ? " (" + k.getNomeBebe() + ")" : "");
        return entity.getClass().getSimpleName() + " #" + id;
    }

    static String buildSummary(Object entity, Object previous, RevisionType type) {
        if (entity instanceof Artesanato a) {
            if (type == RevisionType.MOD && previous instanceof Artesanato prev) {
                List<String> changes = new ArrayList<>();
                if (!Objects.equals(prev.getQuantidade(), a.getQuantidade())) {
                    changes.add("Estoque: " + prev.getQuantidade() + " > " + a.getQuantidade());
                }
                if ((prev.getPreco() == null) != (a.getPreco() == null)
                        || (prev.getPreco() != null && prev.getPreco().compareTo(a.getPreco()) != 0)) {
                    changes.add("Preço: " + moeda(prev.getPreco()) + " > " + moeda(a.getPreco()));
                }
                if (!Objects.equals(prev.getNome(), a.getNome())) {
                    changes.add("Nome: " + prev.getNome() + " > " + a.getNome());
                }
                if (!changes.isEmpty()) return String.join(" • ", changes);
            }
            return "Preço: " + moeda(a.getPreco()) + " • Estoque: " + a.getQuantidade() + " un.";
        }
        if (entity instanceof ItemDoacao i) {
            if (type == RevisionType.MOD && previous instanceof ItemDoacao prev) {
                if (!Objects.equals(prev.getQuantidadeEstoque(), i.getQuantidadeEstoque())) {
                    int delta = (i.getQuantidadeEstoque() != null ? i.getQuantidadeEstoque() : 0)
                            - (prev.getQuantidadeEstoque() != null ? prev.getQuantidadeEstoque() : 0);
                    String sign = delta > 0 ? "+" + delta : String.valueOf(delta);
                    return "Quantidade: " + prev.getQuantidadeEstoque() + " > " + i.getQuantidadeEstoque() + " (" + sign + ")";
                }
            }
            return "Categoria: " + safe(i.getCategoria(), "-") + " • Estoque: " + i.getQuantidadeEstoque() + " un.";
        }
        if (entity instanceof Venda v) {
            if (type == RevisionType.MOD && previous instanceof Venda prev && !Objects.equals(prev.getStatusPagamento(), v.getStatusPagamento())) {
                return "Status: " + prev.getStatusPagamento() + " > " + v.getStatusPagamento() + " • Total: " + moeda(v.getValorTotal());
            }
            String cliente = v.getNomeCliente() != null && !v.getNomeCliente().isBlank() ? " • Cliente: " + v.getNomeCliente() : "";
            return "Total: " + moeda(v.getValorTotal()) + " • " + v.getFormaPagamento() + " • " + v.getStatusPagamento() + cliente;
        }
        if (entity instanceof EventoBazar e) {
            if (type == RevisionType.MOD && previous instanceof EventoBazar prev && !Objects.equals(prev.getStatus(), e.getStatus())) {
                return "Status: " + prev.getStatus() + " > " + e.getStatus();
            }
            return "Status: " + e.getStatus() + (e.getLocal() != null ? " • " + e.getLocal() : "");
        }
        if (entity instanceof DoacaoFinanceira d) {
            return "Valor: " + moeda(d.getValor()) + " • " + d.getFormaPagamento();
        }
        if (entity instanceof Gestante g) {
            return "DPP: " + (g.getDataPrevistaParto() != null ? g.getDataPrevistaParto() : "-")
                    + (g.getContato() != null ? " • " + g.getContato() : "");
        }
        if (entity instanceof Kit k) {
            if (type == RevisionType.MOD && previous instanceof Kit prev && !Objects.equals(prev.getStatus(), k.getStatus())) {
                return "Status: " + prev.getStatus() + " > " + k.getStatus();
            }
            return "Status: " + k.getStatus();
        }
        return mapRevisionType(type);
    }

    private static String moeda(BigDecimal valor) {
        if (valor == null) return "R$ 0,00";
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    private static String safe(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }
}
