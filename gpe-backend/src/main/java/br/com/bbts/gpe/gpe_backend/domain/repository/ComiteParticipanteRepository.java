package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.ComiteParticipante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComiteParticipanteRepository extends JpaRepository<ComiteParticipante, UUID> {
    List<ComiteParticipante> findByComiteIdOrderByNomeAsc(UUID comiteId);
    Optional<ComiteParticipante> findByIdAndComiteId(UUID id, UUID comiteId);
    boolean existsByComiteId(UUID comiteId);
}
