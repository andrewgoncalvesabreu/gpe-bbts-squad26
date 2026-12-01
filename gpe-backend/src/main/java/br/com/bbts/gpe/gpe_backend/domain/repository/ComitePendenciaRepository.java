package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.ComitePendencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComitePendenciaRepository extends JpaRepository<ComitePendencia, UUID> {
    List<ComitePendencia> findByReuniaoIdOrderByPrazoAsc(UUID reuniaoId);
    boolean existsByReuniaoId(UUID reuniaoId);

    List<ComitePendencia> findAllByOrderByPrazoAsc();

    List<ComitePendencia> findByReuniaoComiteIdOrderByPrazoAsc(UUID comiteId);
}
