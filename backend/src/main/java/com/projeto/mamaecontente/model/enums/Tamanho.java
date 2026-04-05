package com.projeto.mamaecontente.model.enums;

public enum Tamanho {
    RN("Recém-nascido"),
    P("Pequeno"),
    M("Médio"),
    G("Grande"),
    ANO_1("1 Ano"),
    NAO_SE_APLICA("Não se aplica");

    private String descricao;

    Tamanho(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
