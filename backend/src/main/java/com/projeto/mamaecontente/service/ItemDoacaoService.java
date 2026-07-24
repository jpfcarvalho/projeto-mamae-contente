package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.model.enums.Tamanho;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ItemDoacaoService {

    ItemDoacaoDTO salvar(ItemDoacaoDTO dto);

    Page<ItemDoacaoDTO> listarTodos(String categoria, Tamanho tamanho, Pageable pageable);

    ItemDoacaoDTO buscarPorId(Long id);

    ItemDoacaoDTO atualizar(Long id, ItemDoacaoDTO dto);

    void deletar(Long id);
}
