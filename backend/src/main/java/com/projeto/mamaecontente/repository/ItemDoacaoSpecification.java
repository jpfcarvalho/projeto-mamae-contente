package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.Tamanho;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ItemDoacaoSpecification {

    public static Specification<ItemDoacao> comFiltros(String categoria, Tamanho tamanho) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (categoria != null && !categoria.isBlank()) {
                predicates.add(cb.equal(root.get("categoria"), categoria));
            }

            if (tamanho != null) {
                predicates.add(cb.equal(root.get("tamanho"), tamanho));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
