package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.model.enums.Tamanho;

import java.util.List;

public interface ItemDoacaoService {

    ItemDoacaoDTO salvar(ItemDoacaoDTO dto);

    List<ItemDoacaoDTO> listarTodos(String categoria, Tamanho tamanho);

    ItemDoacaoDTO buscarPorId(Long id);

    ItemDoacaoDTO atualizar(Long id, ItemDoacaoDTO dto);

    void deletar(Long id);
}
