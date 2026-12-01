package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record MetaIndicadorDTO(UUID id, UUID indicadorId, String nome, BigDecimal valorAlvo,
                               LocalDate dataInicio, LocalDate dataFim) {
}
