package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * MVP de apuração: registra valores numéricos; o indicador agrega medições por SOMA, MÉDIA ou CONTAGEM
 * (MÉDIA é armazenada como MEDIA). Não há fontes externas nem execução de fórmulas arbitrárias.
 */
public record MedicaoIndicadorRequestDTO(
        @NotNull @Digits(integer = 15, fraction = 4) BigDecimal valor,
        @NotNull LocalDate dataMedicao,
        @Size(max = 5000) String observacao) {
}
