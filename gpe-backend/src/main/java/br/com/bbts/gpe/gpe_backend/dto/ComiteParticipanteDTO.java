package br.com.bbts.gpe.gpe_backend.dto;

import java.util.UUID;

public record ComiteParticipanteDTO(
        UUID id,
        UUID comiteId,
        String nome,
        String cargo,
        String email) {
}
