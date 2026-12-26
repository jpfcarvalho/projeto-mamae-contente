package com.projeto.mamaecontente.model;

import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.enums.Genero;
import com.projeto.mamaecontente.model.enums.Tamanho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Table(name = "item_doacao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ItemDoacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 50)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private Tamanho tamanho;

    @Enumerated(EnumType.STRING)
    @Column(length = 1)
    private Genero genero;

    @Column(name = "quantidade_estoque", nullable = false)
    @Builder.Default
    private Integer quantidadeEstoque = 0;

    @Column(name = "url_imagem")
    private String urlImagem;

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade para baixar deve ser maior que zero.");
        }
        if (this.quantidadeEstoque < quantidade) {
            throw new RegraNegocioException("Estoque insuficiente para baixar.");
        }
        this.quantidadeEstoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade para repor deve ser maior que zero.");
        }
        this.quantidadeEstoque += quantidade;
    }
}
