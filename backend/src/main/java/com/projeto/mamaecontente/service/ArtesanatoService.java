package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ArtesanatoDTO;

import java.util.List;

public interface ArtesanatoService {

    List<ArtesanatoDTO> listar();

    ArtesanatoDTO buscarPorId(Long id);

    ArtesanatoDTO salvar(ArtesanatoDTO artesanatoDTO);

    ArtesanatoDTO atualizar(Long id, ArtesanatoDTO artesanatoDTO);

    void deletar(Long id);
}
