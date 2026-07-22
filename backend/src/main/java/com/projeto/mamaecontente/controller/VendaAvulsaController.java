package com.projeto.mamaecontente.controller;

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

    @PostMapping
    public VendaDTO criar(@RequestBody @Valid VendaDTO dto) {
        return service.realizarVendaAvulsa(dto);
    }
}
