package com.projeto.mamaecontente.ong.gestante;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ong/gestantes")
@RequiredArgsConstructor
public class GestanteController {

    private final GestanteService service;

    @GetMapping
    @PreAuthorize("hasRole('ONG')")
    public ResponseEntity<Page<GestanteDTO>> listarTodas(Pageable pageable) {
        return ResponseEntity.ok(service.listarTodas(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ONG')")
    public ResponseEntity<GestanteDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ONG_GESTANTE_CADASTRAR')")
    public ResponseEntity<GestanteDTO> criar(@RequestBody @Valid GestanteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ONG_GESTANTE_CADASTRAR')")
    public ResponseEntity<GestanteDTO> atualizar(@PathVariable Long id, @RequestBody @Valid GestanteDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ONG_GESTANTE_EXCLUIR')")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
