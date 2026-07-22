package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.service.VendaService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/eventos/{eventoId}/vendas")
@AllArgsConstructor
public class VendaController {

    private final VendaService service;

    @GetMapping
    public List<VendaDTO> listar(@PathVariable Long eventoId) {
        return service.listarVendasPorEvento(eventoId);
    }

    @PostMapping
    public VendaDTO realizarVenda(@PathVariable Long eventoId, @RequestBody @Valid VendaDTO dto) {
        return service.realizarVenda(eventoId, dto);
    }

    @PatchMapping("/{vendaId}/pagamento")
    public VendaDTO atualizarPagamento(
            @PathVariable Long vendaId,
            @RequestParam StatusPagamento status,
            @RequestParam(required = false) FormaPagamento formaPagamento,
            @RequestParam(required = false) BigDecimal valorPago
    ) {
        return service.atualizarStatusPagamento(vendaId, status, formaPagamento, valorPago);
    }
}
