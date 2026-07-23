package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.service.VendaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendas")
@AllArgsConstructor
public class VendaQueryController {
    private final VendaService service;

    @GetMapping("/{vendaId}")
    public VendaDTO buscarPorId(@PathVariable Long vendaId) {
        return service.buscarPorId(vendaId);
    }
}
