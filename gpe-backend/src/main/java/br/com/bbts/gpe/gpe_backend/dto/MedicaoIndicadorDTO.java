package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record MedicaoIndicadorDTO(UUID id, UUID indicadorId, BigDecimal valor, LocalDate dataMedicao,
                                  String observacao) {
}
