package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ComitePendenciaStatusDTO(
        @NotBlank @Pattern(regexp = "ABERTA|EM_ANDAMENTO|CONCLUIDA") String status) {
}
