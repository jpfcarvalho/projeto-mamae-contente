package com.projeto.mamaecontente.ong.kit;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ong/kits")
@RequiredArgsConstructor
public class KitController {

    private final KitService service;

    @GetMapping
    @PreAuthorize("hasRole('ONG')")
    public ResponseEntity<Page<KitDTO>> listarTodos(Pageable pageable) {
        return ResponseEntity.ok(service.listarTodos(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ONG')")
    public ResponseEntity<KitDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ONG_KIT_MONTAR')")
    public ResponseEntity<KitDTO> criar(@RequestParam Long gestanteId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(gestanteId));
    }

    @PostMapping("/{kitId}/itens")
    @PreAuthorize("hasRole('ONG_KIT_MONTAR')")
    public ResponseEntity<KitDTO> adicionarItem(@PathVariable Long kitId, @RequestBody @Valid KitItemDTO dto) {
        return ResponseEntity.ok(service.adicionarItem(kitId, dto));
    }

    @DeleteMapping("/{kitId}/itens/{kitItemId}")
    @PreAuthorize("hasRole('ONG_KIT_MONTAR')")
    public ResponseEntity<KitDTO> removerItem(@PathVariable Long kitId, @PathVariable Long kitItemId) {
        return ResponseEntity.ok(service.removerItem(kitId, kitItemId));
    }

    @PostMapping("/{kitId}/entregar")
    @PreAuthorize("hasRole('ONG_KIT_ENTREGAR')")
    public ResponseEntity<KitDTO> entregar(@PathVariable Long kitId) {
        return ResponseEntity.ok(service.entregar(kitId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ONG_KIT_MONTAR')")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
