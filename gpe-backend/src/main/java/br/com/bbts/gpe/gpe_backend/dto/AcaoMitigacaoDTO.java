package br.com.bbts.gpe.gpe_backend.dto;

import br.com.bbts.gpe.gpe_backend.domain.model.StatusAcaoMitigacao;

import java.time.LocalDate;
import java.util.UUID;

public record AcaoMitigacaoDTO(
        UUID id,
        UUID riscoId,
        String descricao,
        String responsavel,
        LocalDate prazo,
        StatusAcaoMitigacao status
) {}
