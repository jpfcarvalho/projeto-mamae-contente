package com.projeto.mamaecontente.admin;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class RolePresetCatalog {

    private RolePresetCatalog() {}

    public static final List<String> ROLES_CAIXA_PDV = List.of(
            "COMERCIAL",
            "COMERCIAL_ARTESANATO_VISUALIZAR",
            "COMERCIAL_BAZAR_VISUALIZAR",
            "COMERCIAL_PDV_REALIZAR",
            "COMERCIAL_VENDA_AVULSA_REALIZAR",
            "COMERCIAL_VENDA_VISUALIZAR",
            "COMERCIAL_FIADO_CADASTRAR"
    );

    public static final List<String> ROLES_COORDENACAO_COMERCIAL = List.of(
            "COMERCIAL",
            "COMERCIAL_ARTESANATO_VISUALIZAR",
            "COMERCIAL_ARTESANATO_CADASTRAR",
            "COMERCIAL_ARTESANATO_EXCLUIR",
            "COMERCIAL_BAZAR_VISUALIZAR",
            "COMERCIAL_BAZAR_CADASTRAR",
            "COMERCIAL_BAZAR_EXCLUIR",
            "COMERCIAL_PDV_REALIZAR",
            "COMERCIAL_VENDA_AVULSA_REALIZAR",
            "COMERCIAL_VENDA_VISUALIZAR",
            "COMERCIAL_VENDA_EXCLUIR",
            "COMERCIAL_FIADO_CADASTRAR",
            "COMERCIAL_CAIXA_VISUALIZAR",
            "COMERCIAL_CAIXA_LANCAR",
            "COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR"
    );

    public static final List<String> ROLES_VOLUNTARIA_ONG = List.of(
            "ONG",
            "ONG_ITEMDOACAO_CADASTRAR",
            "ONG_GESTANTE_CADASTRAR",
            "ONG_KIT_MONTAR",
            "ONG_KIT_ENTREGAR"
    );

    public static final List<String> ROLES_ADMINISTRADORA;
    public static final Set<String> MANAGED_ROLES;

    static {
        Set<String> all = new LinkedHashSet<>();
        all.add("ADMIN");
        all.addAll(ROLES_COORDENACAO_COMERCIAL);
        all.addAll(ROLES_VOLUNTARIA_ONG);
        all.add("ONG_ITEMDOACAO_EXCLUIR");
        all.add("ONG_GESTANTE_EXCLUIR");
        ROLES_ADMINISTRADORA = List.copyOf(all);
        MANAGED_ROLES = Collections.unmodifiableSet(all);
    }

    public static List<RolePresetDTO> basePresets() {
        return List.of(
                new RolePresetDTO(
                        "ADMINISTRADORA",
                        "Administradora",
                        "Acesso total, auditoria e gestão de voluntárias",
                        ROLES_ADMINISTRADORA,
                        List.of(
                                "Gerenciar voluntárias, perfis e encerrar sessões",
                                "Consultar auditoria completa de dados (_aud)",
                                "Acesso irrestrito aos módulos Comercial e ONG"
                        ),
                        List.of(),
                        0
                ),
                new RolePresetDTO(
                        "COORDENACAO_COMERCIAL",
                        "Coordenação Comercial",
                        "Bazares, estoque, caixa e fechamento financeiro",
                        ROLES_COORDENACAO_COMERCIAL,
                        List.of(
                                "Criar e gerenciar bazares e estoque de artesanatos",
                                "Consultar caixa, lançar doações financeiras e gerir fiados",
                                "Realizar e estornar vendas"
                        ),
                        List.of("Acessar auditoria ou gerenciar voluntárias"),
                        0
                ),
                new RolePresetDTO(
                        "CAIXA_PDV",
                        "Caixa / PDV",
                        "Vendas online/offline e consulta de artesanatos",
                        ROLES_CAIXA_PDV,
                        List.of(
                                "Registrar vendas no PDV (online e offline)",
                                "Consultar catálogo de artesanatos",
                                "Visualizar eventos de bazar ativos"
                        ),
                        List.of("Excluir vendas ou alterar lançamentos do caixa"),
                        0
                ),
                new RolePresetDTO(
                        "VOLUNTARIA_ONG",
                        "Voluntária ONG",
                        "Gestantes, doações e montagem/entrega de kits",
                        ROLES_VOLUNTARIA_ONG,
                        List.of(
                                "Cadastrar e atualizar estoque de doações",
                                "Cadastrar gestantes e acompanhar histórico",
                                "Montar e entregar kits enxoval"
                        ),
                        List.of("Excluir cadastros da ONG ou acessar o Caixa"),
                        0
                )
        );
    }

    public static String detectPresetName(List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return "Sem perfil";
        }
        Set<String> roleSet = roles.stream()
                .filter(r -> r != null && !r.isBlank())
                .collect(java.util.stream.Collectors.toSet());
        if (roleSet.isEmpty()) {
            return "Sem perfil";
        }
        if (roleSet.contains("ADMIN")) {
            return "Administradora";
        }
        if (roleSet.contains("COMERCIAL_CAIXA_LANCAR") || roleSet.contains("COMERCIAL_BAZAR_CADASTRAR")) {
            return "Coordenação Comercial";
        }
        if (roleSet.contains("COMERCIAL_PDV_REALIZAR") || roleSet.contains("COMERCIAL")) {
            return "Caixa / PDV";
        }
        if (roleSet.contains("ONG")) {
            return "Voluntária ONG";
        }
        return "Personalizado";
    }
}
