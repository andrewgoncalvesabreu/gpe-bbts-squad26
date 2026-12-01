package br.com.bbts.gpe.gpe_backend.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tb_comite_reuniao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComiteReuniao {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comite_id", nullable = false)
    @JsonIgnore
    private Comite comite;

    @Column(name = "data_reuniao", nullable = false)
    private LocalDateTime dataReuniao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String pauta;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String ata;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String deliberacoes;

    @ManyToMany
    @JoinTable(name = "tb_comite_reuniao_participante",
            joinColumns = @JoinColumn(name = "reuniao_id"),
            inverseJoinColumns = @JoinColumn(name = "participante_id"))
    @Builder.Default
    private List<ComiteParticipante> participantes = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;
}
