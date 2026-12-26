package com.projeto.mamaecontente.model;

import com.projeto.mamaecontente.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.envers.Audited;
import java.math.BigDecimal;

@Entity
@Audited
@Table(name = "artesanato")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Artesanato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private String nome;

    @Column(length = 4000)
    private String descricao;

    private BigDecimal preco;

    private Integer quantidade;

    private String urlImagem;

    public void baixarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new RegraNegocioException("A quantidade para baixar deve ser maior que zero.");
        }
        if (this.quantidade < qtd) {
            throw new RegraNegocioException("Estoque insuficiente para o item: " + this.nome);
        }
        this.quantidade -= qtd;
    }

    public void reporEstoque(int qtd) {
        if (qtd <= 0) {
            throw new RegraNegocioException("A quantidade para repor deve ser maior que zero.");
        }
        this.quantidade += qtd;
    }
}
