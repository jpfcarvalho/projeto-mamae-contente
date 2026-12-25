package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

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

    @PreAuthorize("hasRole('COMERCIAL_VENDA_VISUALIZAR')")
    @GetMapping
    public List<VendaDTO> listar(@PathVariable Long eventoId) {
        return service.listarVendasPorEvento(eventoId);
    }

    @PreAuthorize("hasRole('COMERCIAL_PDV_REALIZAR')")
    @PostMapping
    public VendaDTO realizarVenda(@PathVariable Long eventoId, @RequestBody @Valid VendaDTO dto) {
        return service.realizarVenda(eventoId, dto);
    }

    @PreAuthorize("hasAnyRole('COMERCIAL_PDV_REALIZAR','COMERCIAL_VENDA_AVULSA_REALIZAR','COMERCIAL_FIADO_CADASTRAR')")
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
