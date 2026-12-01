package br.com.bbts.gpe.gpe_backend.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_comite_pendencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComitePendencia {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reuniao_id", nullable = false)
    @JsonIgnore
    private ComiteReuniao reuniao;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(nullable = false, length = 200)
    private String responsavel;

    @Column(nullable = false)
    private LocalDate prazo;

    @Column(nullable = false, length = 30)
    private String status;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;
}
