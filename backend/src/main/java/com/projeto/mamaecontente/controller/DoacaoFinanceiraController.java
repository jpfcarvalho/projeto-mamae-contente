package com.projeto.mamaecontente.controller;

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

    @PostMapping
    public DoacaoFinanceiraDTO criar(@RequestBody @Valid DoacaoFinanceiraDTO dto) {
        return service.criar(dto);
    }

    @GetMapping
    public List<DoacaoFinanceiraDTO> listar() {
        return service.listarTodas();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
