package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.service.VendaService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/vendas")
@AllArgsConstructor
public class VendaQueryController {
    private final VendaService service;

    @GetMapping("/{vendaId}")
    public VendaDTO buscarPorId(@PathVariable Long vendaId) {
        return service.buscarPorId(vendaId);
    }

    @PatchMapping("/{vendaId}/pagamento")
    public VendaDTO quitarVenda(
            @PathVariable Long vendaId,
            @RequestParam StatusPagamento status,
            @RequestParam(required = false) FormaPagamento formaPagamento,
            @RequestParam(required = false) BigDecimal valorPago
    ) {
        return service.atualizarStatusPagamento(vendaId, status, formaPagamento, valorPago);
    }
}
