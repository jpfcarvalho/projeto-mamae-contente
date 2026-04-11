package com.projeto.mamaecontente.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "artesanato")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Artesanato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(length = 4000)
    private String descricao;

    private BigDecimal preco;

    private Integer quantidade;

    private String urlImagem;

    public void baixarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade para baixar deve ser maior que zero.");
        }
        if (this.quantidade < qtd) {
            throw new IllegalArgumentException("Estoque insuficiente para o item: " + this.nome);
        }
        this.quantidade -= qtd;
    }
}
