package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.projeto.mamaecontente.dto.EventoBazarDTO;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.service.EventoBazarService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/eventos")
@AllArgsConstructor
public class EventoBazarController {

    private final EventoBazarService service;

    @PreAuthorize("hasRole('COMERCIAL_BAZAR_VISUALIZAR')")
    @GetMapping
    public Page<EventoBazarDTO> listar(@PageableDefault(size = 20) Pageable pageable) {
        return service.listarTodos(pageable);
    }

    @PreAuthorize("hasRole('COMERCIAL_BAZAR_VISUALIZAR')")
    @GetMapping("/{id}")
    public EventoBazarDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PreAuthorize("hasRole('COMERCIAL_BAZAR_CADASTRAR')")
    @PostMapping
    public EventoBazarDTO criar(@RequestBody @Valid EventoBazarDTO dto) {
        return service.salvar(dto);
    }

    @PreAuthorize("hasRole('COMERCIAL_BAZAR_CADASTRAR')")
    @PutMapping("/{id}")
    public EventoBazarDTO atualizar(@PathVariable Long id, @RequestBody @Valid EventoBazarDTO dto) {
        return service.atualizarEvento(id, dto);
    }

    @PreAuthorize("hasRole('COMERCIAL_BAZAR_CADASTRAR')")
    @PatchMapping("/{id}/status")
    public EventoBazarDTO atualizarStatus(@PathVariable Long id, @RequestParam StatusEventoBazar status) {
        return service.atualizarStatus(id, status);
    }
}
