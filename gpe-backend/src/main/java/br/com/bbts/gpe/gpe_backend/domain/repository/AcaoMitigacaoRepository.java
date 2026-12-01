package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.AcaoMitigacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcaoMitigacaoRepository extends JpaRepository<AcaoMitigacao, UUID> {
    List<AcaoMitigacao> findByRiscoIdOrderByPrazoAsc(UUID riscoId);
    Optional<AcaoMitigacao> findByIdAndRiscoId(UUID id, UUID riscoId);
}
