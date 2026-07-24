package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ArtesanatoDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ArtesanatoService {

    Page<ArtesanatoDTO> listar(Pageable pageable);

    ArtesanatoDTO buscarPorId(Long id);

    ArtesanatoDTO salvar(ArtesanatoDTO artesanatoDTO);

    ArtesanatoDTO atualizar(Long id, ArtesanatoDTO artesanatoDTO);

    void deletar(Long id);
}
