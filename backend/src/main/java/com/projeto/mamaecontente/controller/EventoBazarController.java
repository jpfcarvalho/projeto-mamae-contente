package com.projeto.mamaecontente.controller;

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

    @GetMapping
    public Page<EventoBazarDTO> listar(@PageableDefault(size = 20) Pageable pageable) {
        return service.listarTodos(pageable);
    }

    @GetMapping("/{id}")
    public EventoBazarDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public EventoBazarDTO criar(@RequestBody @Valid EventoBazarDTO dto) {
        return service.salvar(dto);
    }

    @PutMapping("/{id}")
    public EventoBazarDTO atualizar(@PathVariable Long id, @RequestBody @Valid EventoBazarDTO dto) {
        return service.atualizarEvento(id, dto);
    }

    @PatchMapping("/{id}/status")
    public EventoBazarDTO atualizarStatus(@PathVariable Long id, @RequestParam StatusEventoBazar status) {
        return service.atualizarStatus(id, status);
    }
}
