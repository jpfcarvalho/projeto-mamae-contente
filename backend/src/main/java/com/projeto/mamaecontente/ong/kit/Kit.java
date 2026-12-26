package com.projeto.mamaecontente.ong.kit;

import com.projeto.mamaecontente.model.enums.StatusKit;
import com.projeto.mamaecontente.ong.gestante.Gestante;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Audited
@Table(name = "kit")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Kit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestante_id", nullable = false)
    private Gestante gestante;

    @Column(name = "nome_bebe", length = 100)
    private String nomeBebe;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusKit status = StatusKit.MONTAGEM;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "data_entrega")
    private LocalDateTime dataEntrega;
}
