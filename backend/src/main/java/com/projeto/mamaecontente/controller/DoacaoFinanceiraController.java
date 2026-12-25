package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.projeto.mamaecontente.dto.DoacaoFinanceiraDTO;
import com.projeto.mamaecontente.service.DoacaoFinanceiraService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doacoes-financeiras")
@AllArgsConstructor
public class DoacaoFinanceiraController {

    private final DoacaoFinanceiraService service;

    @PreAuthorize("hasRole('COMERCIAL_CAIXA_LANCAR')")
    @PostMapping
    public DoacaoFinanceiraDTO criar(@RequestBody @Valid DoacaoFinanceiraDTO dto) {
        return service.criar(dto);
    }

    @PreAuthorize("hasRole('COMERCIAL_CAIXA_VISUALIZAR')")
    @GetMapping
    public List<DoacaoFinanceiraDTO> listar() {
        return service.listarTodas();
    }

    @PreAuthorize("hasRole('COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
