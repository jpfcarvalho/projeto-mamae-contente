package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.DoacaoFinanceiraDTO;
import java.util.List;

public interface DoacaoFinanceiraService {
    DoacaoFinanceiraDTO criar(DoacaoFinanceiraDTO dto);
    List<DoacaoFinanceiraDTO> listarTodas();
    void deletar(Long id);
}
