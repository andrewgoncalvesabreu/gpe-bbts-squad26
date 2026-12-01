package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.MedicaoIndicador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedicaoIndicadorRepository extends JpaRepository<MedicaoIndicador, UUID> {
    List<MedicaoIndicador> findByIndicadorIdOrderByDataMedicaoDesc(UUID indicadorId);
}
