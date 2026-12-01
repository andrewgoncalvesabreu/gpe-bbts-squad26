package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.Indicador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IndicadorRepository extends JpaRepository<Indicador, UUID> {
    List<Indicador> findByProjetoIdOrderByDataCriacaoDesc(UUID projetoId);
    List<Indicador> findByParceriaIdOrderByDataCriacaoDesc(UUID parceriaId);
    List<Indicador> findAllByOrderByDataCriacaoDesc();
}
