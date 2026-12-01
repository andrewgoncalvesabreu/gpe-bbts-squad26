package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DashboardIndicadorDTO(
        UUID id,
        String nome,
        String unidade,
        BigDecimal valorAtual,
        BigDecimal valorMeta,
        BigDecimal percentualAtingimento) {
}
