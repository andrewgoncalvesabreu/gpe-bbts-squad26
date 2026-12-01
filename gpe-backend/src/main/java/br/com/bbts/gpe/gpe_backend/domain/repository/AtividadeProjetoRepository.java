package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.AtividadeProjeto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AtividadeProjetoRepository extends JpaRepository<AtividadeProjeto, UUID> {
    List<AtividadeProjeto> findByProjetoIdOrderByDataCriacaoDesc(UUID projetoId);
}
