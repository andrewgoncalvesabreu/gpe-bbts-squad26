package br.com.bbts.gpe.gpe_backend.dto;

import br.com.bbts.gpe.gpe_backend.domain.model.TipoLancamentoFinanceiro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record LancamentoFinanceiroDTO(
        UUID id,
        UUID parceriaId,
        String descricao,
        BigDecimal valor,
        TipoLancamentoFinanceiro tipo,
        LocalDate dataLancamento
) {}
