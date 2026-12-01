package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record IndicadorDTO(UUID id, UUID parceriaId, UUID projetoId, String nome, String descricao, String unidade,
                           String operacaoApuracao, BigDecimal valorApurado, LocalDateTime dataCriacao) {
}
