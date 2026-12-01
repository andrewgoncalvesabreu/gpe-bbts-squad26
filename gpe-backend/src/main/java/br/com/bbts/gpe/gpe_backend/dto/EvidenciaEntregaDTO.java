package br.com.bbts.gpe.gpe_backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record EvidenciaEntregaDTO(UUID id, UUID entregaId, String nomeOriginal, String tipoConteudo,
                                 long tamanhoBytes, LocalDateTime dataCriacao) {
}
