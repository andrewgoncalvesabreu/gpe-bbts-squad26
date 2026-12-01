package br.com.bbts.gpe.gpe_backend.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "tb_comite_participante")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComiteParticipante {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comite_id", nullable = false)
    @JsonIgnore
    private Comite comite;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(nullable = false, length = 150)
    private String cargo;

    @Column(length = 254)
    private String email;
}
