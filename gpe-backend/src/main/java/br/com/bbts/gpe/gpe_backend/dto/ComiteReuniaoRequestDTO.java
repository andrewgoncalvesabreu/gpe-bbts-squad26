package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ComiteReuniaoRequestDTO(
        @NotNull LocalDateTime dataReuniao,
        @NotEmpty @Size(max = 100) List<@NotNull UUID> participantesIds,
        @NotBlank String pauta,
        @NotBlank String ata,
        @NotBlank String deliberacoes) {
}
