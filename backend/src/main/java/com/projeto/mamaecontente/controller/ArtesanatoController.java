package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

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

    @PreAuthorize("hasRole('COMERCIAL_ARTESANATO_VISUALIZAR')")
    @GetMapping
    public Page<ArtesanatoDTO> listar(@PageableDefault(size = 20) Pageable pageable) {
        return artesanatoService.listar(pageable);
    }

    @PreAuthorize("hasRole('COMERCIAL_ARTESANATO_VISUALIZAR')")
    @GetMapping("/{id}")
    public ArtesanatoDTO buscarPorId(@PathVariable Long id) {
        return artesanatoService.buscarPorId(id);
    }

    @PreAuthorize("hasRole('COMERCIAL_ARTESANATO_CADASTRAR')")
    @PostMapping
    public ArtesanatoDTO salvar(@RequestBody @Valid ArtesanatoDTO artesanatoDTO) {
        return artesanatoService.salvar(artesanatoDTO);
    }

    @PreAuthorize("hasRole('COMERCIAL_ARTESANATO_CADASTRAR')")
    @PutMapping("/{id}")
    public ArtesanatoDTO atualizar(@PathVariable Long id, @RequestBody @Valid ArtesanatoDTO artesanatoDTO) {
        return artesanatoService.atualizar(id, artesanatoDTO);
    }

    @PreAuthorize("hasRole('COMERCIAL_ARTESANATO_EXCLUIR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        artesanatoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
