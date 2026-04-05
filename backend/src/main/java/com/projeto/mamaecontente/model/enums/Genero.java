package com.projeto.mamaecontente.model.enums;

public enum Genero {
    M("Masculino"),
    F("Feminino"),
    U("Unissex");

    private String descricao;

    Genero(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
