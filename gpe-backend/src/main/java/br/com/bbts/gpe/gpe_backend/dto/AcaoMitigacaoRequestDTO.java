package br.com.bbts.gpe.gpe_backend.dto;

import br.com.bbts.gpe.gpe_backend.domain.model.StatusAcaoMitigacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AcaoMitigacaoRequestDTO(
        @NotBlank @Size(max = 4000) String descricao,
        @NotBlank @Size(max = 150) String responsavel,
        @NotNull LocalDate prazo,
        @NotNull StatusAcaoMitigacao status
) {}
