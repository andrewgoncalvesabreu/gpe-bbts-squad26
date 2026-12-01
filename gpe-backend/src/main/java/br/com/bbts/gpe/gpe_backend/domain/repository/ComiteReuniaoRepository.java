package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.ComiteReuniao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComiteReuniaoRepository extends JpaRepository<ComiteReuniao, UUID> {
    List<ComiteReuniao> findByComiteIdOrderByDataReuniaoDesc(UUID comiteId);
    Optional<ComiteReuniao> findByIdAndComiteId(UUID id, UUID comiteId);
    boolean existsByComiteId(UUID comiteId);
    boolean existsByParticipantesId(UUID participanteId);
}
