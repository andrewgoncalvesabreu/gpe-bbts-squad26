package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.OrcamentoParceria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrcamentoParceriaRepository extends JpaRepository<OrcamentoParceria, UUID> {
    Optional<OrcamentoParceria> findByParceriaId(UUID parceriaId);
}
