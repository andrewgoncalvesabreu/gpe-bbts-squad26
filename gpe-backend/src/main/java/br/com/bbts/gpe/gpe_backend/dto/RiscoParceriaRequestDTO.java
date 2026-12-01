package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RiscoParceriaRequestDTO(
        @NotBlank @Size(max = 4000) String descricao,
        @NotBlank @Size(max = 150) String responsavel,
        @Min(1) @Max(5) int probabilidade,
        @Min(1) @Max(5) int impacto
) {}
