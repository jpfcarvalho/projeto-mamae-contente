package com.projeto.mamaecontente.admin;

import java.util.List;

public record RolePresetDTO(
        String code,
        String nome,
        String descricao,
        List<String> roles,
        List<String> permissoesAmigaveis,
        List<String> permissoesBloqueadas,
        int usuariosCount
) {}
