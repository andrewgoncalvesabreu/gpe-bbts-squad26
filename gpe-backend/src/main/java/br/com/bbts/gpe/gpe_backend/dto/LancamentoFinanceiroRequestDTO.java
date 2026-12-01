package br.com.bbts.gpe.gpe_backend.dto;

import br.com.bbts.gpe.gpe_backend.domain.model.TipoLancamentoFinanceiro;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LancamentoFinanceiroRequestDTO(
        @NotBlank @Size(max = 300) String descricao,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 12, fraction = 2) BigDecimal valor,
        @NotNull TipoLancamentoFinanceiro tipo,
        @NotNull LocalDate dataLancamento
) {}
