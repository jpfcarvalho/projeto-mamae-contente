package com.projeto.mamaecontente.ong.kit;

import java.util.List;

public interface KitService {
    KitDTO criar(Long gestanteId);
    KitDTO adicionarItem(Long kitId, KitItemDTO dto);
    KitDTO removerItem(Long kitId, Long kitItemId);
    KitDTO entregar(Long kitId);
    KitDTO buscarPorId(Long id);
    List<KitDTO> listarTodos();
    void deletar(Long id);
}
