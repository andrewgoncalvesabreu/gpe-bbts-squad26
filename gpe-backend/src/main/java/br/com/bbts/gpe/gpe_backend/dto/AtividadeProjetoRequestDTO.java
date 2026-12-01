package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AtividadeProjetoRequestDTO(
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank @Size(max = 5000) String descricao,
        @Size(max = 100) String responsavel,
        @NotNull LocalDate dataInicio,
        LocalDate dataFim,
        @NotBlank @Size(max = 30) String status) {
}
