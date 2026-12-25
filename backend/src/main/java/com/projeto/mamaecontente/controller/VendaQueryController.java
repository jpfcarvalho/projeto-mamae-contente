package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.service.VendaService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/vendas")
@AllArgsConstructor
public class VendaQueryController {
    private final VendaService service;

    @PreAuthorize("hasRole('COMERCIAL_VENDA_VISUALIZAR')")
    @GetMapping("/{vendaId}")
    public VendaDTO buscarPorId(@PathVariable Long vendaId) {
        return service.buscarPorId(vendaId);
    }

    @PreAuthorize("hasRole('COMERCIAL_VENDA_VISUALIZAR')")
    @GetMapping("/bazar")
    public List<VendaDTO> listarBazar() {
        return service.listarVendasBazar();
    }

    @PreAuthorize("hasRole('COMERCIAL_VENDA_VISUALIZAR')")
    @GetMapping("/avulsas")
    public List<VendaDTO> listarAvulsas() {
        return service.listarVendasAvulsas();
    }

    @PreAuthorize("hasRole('COMERCIAL_VENDA_EXCLUIR')")
    @DeleteMapping("/{vendaId}")
    public ResponseEntity<Void> deletar(@PathVariable Long vendaId) {
        service.deletarVenda(vendaId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('COMERCIAL_PDV_REALIZAR','COMERCIAL_VENDA_AVULSA_REALIZAR','COMERCIAL_FIADO_CADASTRAR')")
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
