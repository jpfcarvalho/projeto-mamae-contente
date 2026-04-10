package com.projeto.mamaecontente.dto;

import com.projeto.mamaecontente.model.enums.Genero;
import com.projeto.mamaecontente.model.enums.Tamanho;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ItemDoacaoDTO(
        Long id,

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotBlank(message = "A categoria é obrigatória")
        String categoria,

        Tamanho tamanho,

        @NotNull(message = "O gênero é obrigatório")
        Genero genero,

        @NotNull(message = "A quantidade de estoque é obrigatória")
        @Min(value = 0, message = "A quantidade de estoque não pode ser negativa")
        Integer quantidadeEstoque,

        String urlImagem
) {
}
