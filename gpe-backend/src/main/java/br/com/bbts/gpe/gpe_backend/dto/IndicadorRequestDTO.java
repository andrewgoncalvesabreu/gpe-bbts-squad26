package br.com.bbts.gpe.gpe_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record IndicadorRequestDTO(
        UUID parceriaId,
        UUID projetoId,
        @NotBlank @Size(max = 200) String nome,
        @Size(max = 5000) String descricao,
        @NotBlank @Size(max = 80) String unidade,
        @NotBlank @Pattern(regexp = "SOMA|MEDIA|MÉDIA|CONTAGEM") String operacaoApuracao) {
}
