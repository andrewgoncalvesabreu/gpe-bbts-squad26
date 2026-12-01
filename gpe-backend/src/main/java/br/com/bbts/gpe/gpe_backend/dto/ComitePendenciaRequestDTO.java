package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ComitePendenciaRequestDTO(
        @NotBlank @Size(max = 2000) String descricao,
        @NotBlank @Size(max = 200) String responsavel,
        @NotNull LocalDate prazo,
        @NotBlank @Pattern(regexp = "ABERTA|EM_ANDAMENTO|CONCLUIDA") String status) {
}
