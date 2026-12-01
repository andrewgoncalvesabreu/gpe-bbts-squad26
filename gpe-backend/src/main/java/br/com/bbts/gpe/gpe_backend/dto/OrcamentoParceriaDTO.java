package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrcamentoParceriaDTO(
        UUID parceriaId,
        BigDecimal valorOrcado,
        BigDecimal valorExecutado,
        BigDecimal saldo,
        LocalDateTime dataAtualizacao
) {}
