package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.CaixaConsolidadoDTO;
import com.projeto.mamaecontente.dto.ExtratoDTO;
import com.projeto.mamaecontente.dto.FiadoDTO;
import java.util.List;

public interface CaixaService {
    CaixaConsolidadoDTO consolidado();
    List<FiadoDTO> fiados();
    List<ExtratoDTO> extrato();
}
