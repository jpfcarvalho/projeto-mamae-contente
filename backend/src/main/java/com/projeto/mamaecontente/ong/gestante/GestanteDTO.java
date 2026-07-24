package com.projeto.mamaecontente.ong.gestante;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record GestanteDTO(
        Long id,

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        String endereco,
        String contato,

        @NotNull(message = "A data prevista de parto é obrigatória")
        LocalDate dataPrevistaParto,

        LocalDate dataCadastro,
        String observacoes
) {}
