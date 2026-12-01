package br.com.bbts.gpe.gpe_backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AtividadeProjetoDTO(UUID id, UUID projetoId, String titulo, String descricao, String responsavel,
                                  LocalDate dataInicio, LocalDate dataFim, String status, LocalDateTime dataCriacao) {
}
