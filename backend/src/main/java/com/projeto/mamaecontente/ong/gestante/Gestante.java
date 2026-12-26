package com.projeto.mamaecontente.ong.gestante;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import java.time.LocalDate;

@Entity
@Audited
@Table(name = "gestante")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Gestante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 255)
    private String endereco;

    @Column(length = 50)
    private String contato;

    @Column(name = "data_prevista_parto", nullable = false)
    private LocalDate dataPrevistaParto;

    @Column(name = "data_cadastro")
    private LocalDate dataCadastro;

    @Column(length = 500)
    private String observacoes;
}
