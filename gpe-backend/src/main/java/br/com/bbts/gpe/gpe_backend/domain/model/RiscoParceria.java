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
@Table(name = "tb_risco_parceria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiscoParceria {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parceria_id", nullable = false)
    @JsonIgnore
    private Parceria parceria;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, length = 150)
    private String responsavel;

    @Column(nullable = false)
    private Integer probabilidade;

    @Column(nullable = false)
    private Integer impacto;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Builder.Default
    @OneToMany(mappedBy = "risco", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AcaoMitigacao> acoes = new ArrayList<>();
}
