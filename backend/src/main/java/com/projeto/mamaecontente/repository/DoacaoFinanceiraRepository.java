package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.DoacaoFinanceira;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoacaoFinanceiraRepository extends JpaRepository<DoacaoFinanceira, Long> {
    List<DoacaoFinanceira> findAllByOrderByDataHoraDesc();
}
