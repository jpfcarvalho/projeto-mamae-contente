package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.model.enums.Tamanho;
import com.projeto.mamaecontente.service.ItemDoacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doacoes")
@RequiredArgsConstructor
public class ItemDoacaoController {

    private final ItemDoacaoService service;

    @PostMapping
    public ResponseEntity<ItemDoacaoDTO> salvar(@RequestBody @Valid ItemDoacaoDTO dto) {
        ItemDoacaoDTO salvo = service.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @GetMapping
    public ResponseEntity<List<ItemDoacaoDTO>> listarTodos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Tamanho tamanho
    ) {
        List<ItemDoacaoDTO> itens = service.listarTodos(categoria, tamanho);
        return ResponseEntity.ok(itens);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDoacaoDTO> buscarPorId(@PathVariable Long id) {
        ItemDoacaoDTO dto = service.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemDoacaoDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ItemDoacaoDTO dto
    ) {
        ItemDoacaoDTO atualizado = service.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
