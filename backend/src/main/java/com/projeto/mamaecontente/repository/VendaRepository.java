package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import com.projeto.mamaecontente.model.enums.StatusPagamento;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    Optional<Venda> findByClientRequestId(String clientRequestId);
    List<Venda> findByEventoId(Long eventoId);
    List<Venda> findByEventoIdIsNull();
    List<Venda> findByEventoIdIsNotNull();
    List<Venda> findAllByOrderByDataHoraDesc();
    List<Venda> findByStatusPagamentoOrderByDataHoraDesc(StatusPagamento status);
}
