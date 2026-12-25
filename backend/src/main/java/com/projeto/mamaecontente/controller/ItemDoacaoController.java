package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.model.enums.Tamanho;
import com.projeto.mamaecontente.service.ItemDoacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doacoes")
@RequiredArgsConstructor
public class ItemDoacaoController {

    private final ItemDoacaoService service;

    @PreAuthorize("hasRole('ONG_ITEMDOACAO_CADASTRAR')")
    @PostMapping
    public ResponseEntity<ItemDoacaoDTO> salvar(@RequestBody @Valid ItemDoacaoDTO dto) {
        ItemDoacaoDTO salvo = service.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PreAuthorize("hasRole('ONG')")
    @GetMapping
    public ResponseEntity<Page<ItemDoacaoDTO>> listarTodos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Tamanho tamanho,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(service.listarTodos(categoria, tamanho, pageable));
    }

    @PreAuthorize("hasRole('ONG')")
    @GetMapping("/{id}")
    public ResponseEntity<ItemDoacaoDTO> buscarPorId(@PathVariable Long id) {
        ItemDoacaoDTO dto = service.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    @PreAuthorize("hasRole('ONG_ITEMDOACAO_CADASTRAR')")
    @PutMapping("/{id}")
    public ResponseEntity<ItemDoacaoDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ItemDoacaoDTO dto
    ) {
        ItemDoacaoDTO atualizado = service.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @PreAuthorize("hasRole('ONG_ITEMDOACAO_EXCLUIR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
