package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.dto.CaixaConsolidadoDTO;
import com.projeto.mamaecontente.dto.ExtratoDTO;
import com.projeto.mamaecontente.dto.FiadoDTO;
import com.projeto.mamaecontente.service.CaixaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/caixa")
@AllArgsConstructor
public class CaixaController {

    private final CaixaService caixaService;

    @GetMapping("/consolidado")
    public CaixaConsolidadoDTO consolidado() {
        return caixaService.consolidado();
    }

    @GetMapping("/fiados")
    public List<FiadoDTO> fiados() {
        return caixaService.fiados();
    }

    @GetMapping("/extrato")
    public List<ExtratoDTO> extrato() {
        return caixaService.extrato();
    }
}
