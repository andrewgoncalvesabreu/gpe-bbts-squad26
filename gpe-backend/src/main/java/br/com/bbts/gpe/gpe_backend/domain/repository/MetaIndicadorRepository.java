package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.MetaIndicador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MetaIndicadorRepository extends JpaRepository<MetaIndicador, UUID> {
    List<MetaIndicador> findByIndicadorIdOrderByDataInicioDesc(UUID indicadorId);
}
