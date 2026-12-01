package br.com.bbts.gpe.gpe_backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResumoDTO(
        long quantidadeParcerias,
        Map<String, Long> parceriasPorStatus,
        BigDecimal totalInvestido,
        List<String> beneficiosEsperados,
        List<DashboardIndicadorDTO> indicadores) {
}
