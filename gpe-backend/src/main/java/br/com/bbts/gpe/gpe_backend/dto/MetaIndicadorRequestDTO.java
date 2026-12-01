package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetaIndicadorRequestDTO(
        @NotBlank @Size(max = 200) String nome,
        @NotNull @Positive @Digits(integer = 15, fraction = 4) BigDecimal valorAlvo,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate dataFim) {
}
