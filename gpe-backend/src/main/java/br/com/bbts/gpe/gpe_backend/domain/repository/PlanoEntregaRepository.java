package br.com.bbts.gpe.gpe_backend.domain.repository;

import br.com.bbts.gpe.gpe_backend.domain.model.PlanoEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PlanoEntregaRepository extends JpaRepository<PlanoEntrega, UUID> {
}
