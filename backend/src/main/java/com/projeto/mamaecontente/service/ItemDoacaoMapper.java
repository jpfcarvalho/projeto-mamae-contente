package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.model.ItemDoacao;
import org.springframework.stereotype.Component;

@Component
public class ItemDoacaoMapper {

    public ItemDoacao toEntity(ItemDoacaoDTO dto) {
        if (dto == null) {
            return null;
        }

        return ItemDoacao.builder()
                .id(dto.id())
                .nome(dto.nome())
                .categoria(dto.categoria())
                .tamanho(dto.tamanho())
                .genero(dto.genero())
                .quantidadeEstoque(dto.quantidadeEstoque())
                .urlImagem(dto.urlImagem())
                .build();
    }

    public ItemDoacaoDTO toDTO(ItemDoacao entity) {
        if (entity == null) {
            return null;
        }

        return new ItemDoacaoDTO(
                entity.getId(),
                entity.getNome(),
                entity.getCategoria(),
                entity.getTamanho(),
                entity.getGenero(),
                entity.getQuantidadeEstoque(),
                entity.getUrlImagem()
        );
    }
}
