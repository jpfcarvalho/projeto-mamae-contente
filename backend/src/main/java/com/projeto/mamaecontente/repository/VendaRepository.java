package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByEventoId(Long eventoId);
}
