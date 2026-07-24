package com.projeto.mamaecontente.controller;

import com.projeto.mamaecontente.dto.ArtesanatoDTO;
import com.projeto.mamaecontente.service.ArtesanatoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/artesanatos")
@AllArgsConstructor
public class ArtesanatoController {

    private final ArtesanatoService artesanatoService;

    @GetMapping
    public Page<ArtesanatoDTO> listar(@PageableDefault(size = 20) Pageable pageable) {
        return artesanatoService.listar(pageable);
    }

    @GetMapping("/{id}")
    public ArtesanatoDTO buscarPorId(@PathVariable Long id) {
        return artesanatoService.buscarPorId(id);
    }

    @PostMapping
    public ArtesanatoDTO salvar(@RequestBody @Valid ArtesanatoDTO artesanatoDTO) {
        return artesanatoService.salvar(artesanatoDTO);
    }

    @PutMapping("/{id}")
    public ArtesanatoDTO atualizar(@PathVariable Long id, @RequestBody ArtesanatoDTO artesanatoDTO) {
        return artesanatoService.atualizar(id, artesanatoDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        artesanatoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
