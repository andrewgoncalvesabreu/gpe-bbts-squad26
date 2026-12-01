package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.EvidenciaEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EvidenciaEntregaRepository extends JpaRepository<EvidenciaEntrega, UUID> {
    List<EvidenciaEntrega> findByEntregaIdOrderByDataCriacaoDesc(UUID entregaId);
}
