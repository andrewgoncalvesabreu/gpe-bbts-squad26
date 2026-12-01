package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.RiscoParceria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiscoParceriaRepository extends JpaRepository<RiscoParceria, UUID> {
    List<RiscoParceria> findByParceriaIdOrderByDataCriacaoDesc(UUID parceriaId);
    Optional<RiscoParceria> findByIdAndParceriaId(UUID id, UUID parceriaId);
}
