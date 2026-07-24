package com.projeto.mamaecontente.ong.gestante;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GestanteService {
    GestanteDTO salvar(GestanteDTO dto);
    Page<GestanteDTO> listarTodas(Pageable pageable);
    GestanteDTO buscarPorId(Long id);
    GestanteDTO atualizar(Long id, GestanteDTO dto);
    void deletar(Long id);
}
