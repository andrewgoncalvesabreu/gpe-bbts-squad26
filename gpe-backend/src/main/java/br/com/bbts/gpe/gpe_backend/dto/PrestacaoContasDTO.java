package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PrestacaoContasDTO(
        UUID parceriaId,
        String parceriaNome,
        BigDecimal valorOrcado,
        BigDecimal totalReceitas,
        BigDecimal valorExecutado,
        BigDecimal saldo,
        List<LancamentoFinanceiroDTO> lancamentos
) {}
