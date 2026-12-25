package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.service.VendaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendas/avulsas")
@AllArgsConstructor
public class VendaAvulsaController {

    private final VendaService service;

    @PreAuthorize("hasRole('COMERCIAL_VENDA_AVULSA_REALIZAR')")
    @PostMapping
    public VendaDTO criar(@RequestBody @Valid VendaDTO dto) {
        return service.realizarVendaAvulsa(dto);
    }
}
