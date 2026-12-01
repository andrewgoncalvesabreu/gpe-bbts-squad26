package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.Comite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComiteRepository extends JpaRepository<Comite, UUID> {
    List<Comite> findAllByOrderByNomeAsc();
    List<Comite> findByParceriaIdOrderByNomeAsc(UUID parceriaId);
    boolean existsByParceriaId(UUID parceriaId);
}
