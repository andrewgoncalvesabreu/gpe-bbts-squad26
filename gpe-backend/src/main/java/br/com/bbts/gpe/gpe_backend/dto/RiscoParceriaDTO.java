package br.com.bbts.gpe.gpe_backend.dto;

import br.com.bbts.gpe.gpe_backend.domain.model.CriticidadeRisco;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record RiscoParceriaDTO(
        UUID id,
        UUID parceriaId,
        String descricao,
        String responsavel,
        int probabilidade,
        int impacto,
        int pontuacao,
        CriticidadeRisco criticidade,
        LocalDateTime dataCriacao,
        List<AcaoMitigacaoDTO> acoes
) {}
