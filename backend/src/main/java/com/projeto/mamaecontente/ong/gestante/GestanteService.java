package com.projeto.mamaecontente.ong.gestante;

import java.util.List;

public interface GestanteService {
    GestanteDTO salvar(GestanteDTO dto);
    List<GestanteDTO> listarTodas();
    GestanteDTO buscarPorId(Long id);
    GestanteDTO atualizar(Long id, GestanteDTO dto);
    void deletar(Long id);
}
