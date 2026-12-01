package br.com.bbts.gpe.gpe_backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ComitePendenciaDTO(
        UUID id,
        UUID reuniaoId,
        UUID comiteId,
        String descricao,
        String responsavel,
        LocalDate prazo,
        String status,
        LocalDateTime dataCriacao) {
}
