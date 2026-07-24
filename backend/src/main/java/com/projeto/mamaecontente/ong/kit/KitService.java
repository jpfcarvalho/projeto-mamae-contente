package com.projeto.mamaecontente.ong.kit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface KitService {
    KitDTO criar(Long gestanteId);
    KitDTO adicionarItem(Long kitId, KitItemDTO dto);
    KitDTO removerItem(Long kitId, Long kitItemId);
    KitDTO entregar(Long kitId);
    KitDTO buscarPorId(Long id);
    Page<KitDTO> listarTodos(Pageable pageable);
    void deletar(Long id);
}
