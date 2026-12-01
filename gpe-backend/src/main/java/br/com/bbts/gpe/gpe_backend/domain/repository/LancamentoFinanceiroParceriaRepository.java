package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.LancamentoFinanceiroParceria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LancamentoFinanceiroParceriaRepository extends JpaRepository<LancamentoFinanceiroParceria, UUID> {
    List<LancamentoFinanceiroParceria> findByParceriaIdOrderByDataLancamentoDesc(UUID parceriaId);
    Optional<LancamentoFinanceiroParceria> findByIdAndParceriaId(UUID id, UUID parceriaId);
}
