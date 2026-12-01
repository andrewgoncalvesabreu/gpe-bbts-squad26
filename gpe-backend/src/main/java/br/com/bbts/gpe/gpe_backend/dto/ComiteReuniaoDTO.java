package br.com.bbts.gpe.gpe_backend.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ComiteReuniaoDTO(
        UUID id,
        UUID comiteId,
        String comiteNome,
        LocalDateTime dataReuniao,
        List<ComiteParticipanteDTO> participantes,
        String pauta,
        String ata,
        String deliberacoes,
        LocalDateTime dataCriacao) {
}
