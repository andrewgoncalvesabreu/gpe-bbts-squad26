package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.Indicador;
import br.com.bbts.gpe.gpe_backend.domain.model.LancamentoFinanceiroParceria;
import br.com.bbts.gpe.gpe_backend.domain.model.MetaIndicador;
import br.com.bbts.gpe.gpe_backend.domain.model.Oportunidade;
import br.com.bbts.gpe.gpe_backend.domain.model.Parceria;
import br.com.bbts.gpe.gpe_backend.domain.model.Projeto;
import br.com.bbts.gpe.gpe_backend.domain.model.TipoLancamentoFinanceiro;
import br.com.bbts.gpe.gpe_backend.domain.repository.IndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.LancamentoFinanceiroParceriaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.MetaIndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.OportunidadeRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ParceriaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ProjetoRepository;
import br.com.bbts.gpe.gpe_backend.dto.DashboardIndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.DashboardResumoDTO;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    private final ParceriaRepository parceriaRepository;
    private final ProjetoRepository projetoRepository;
    private final IndicadorRepository indicadorRepository;
    private final MetaIndicadorRepository metaRepository;
    private final LancamentoFinanceiroParceriaRepository lancamentoRepository;
    private final OportunidadeRepository oportunidadeRepository;

    public DashboardService(
            ParceriaRepository parceriaRepository,
            ProjetoRepository projetoRepository,
            IndicadorRepository indicadorRepository,
            MetaIndicadorRepository metaRepository,
            LancamentoFinanceiroParceriaRepository lancamentoRepository,
            OportunidadeRepository oportunidadeRepository) {
        this.parceriaRepository = parceriaRepository;
        this.projetoRepository = projetoRepository;
        this.indicadorRepository = indicadorRepository;
        this.metaRepository = metaRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.oportunidadeRepository = oportunidadeRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResumoDTO consultar(UUID parceiroId, LocalDate inicio, LocalDate fim, String areaDemandante) {
        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            throw new BusinessException("A data final não pode ser anterior à data inicial");
        }

        LocalDateTime inicioDataHora = inicio == null ? null : inicio.atStartOfDay();
        LocalDateTime fimDataHoraExclusivo = fim == null ? null : fim.plusDays(1).atStartOfDay();
        String area = areaDemandante == null || areaDemandante.isBlank() ? null : areaDemandante.trim();

        List<Oportunidade> oportunidades = oportunidadeRepository.findAll().stream()
                .filter(oportunidade -> parceiroId == null || oportunidade.getParceiro().getId().equals(parceiroId))
                .filter(oportunidade -> area == null || oportunidade.getAreaDemandante().equalsIgnoreCase(area))
                .filter(oportunidade -> dentroDoPeriodo(oportunidade.getDataCriacao(), inicioDataHora, fimDataHoraExclusivo))
                .toList();

        Set<UUID> parceirosDasOportunidades = oportunidades.stream()
                .map(oportunidade -> oportunidade.getParceiro().getId())
                .collect(Collectors.toSet());

        Predicate<Parceria> filtroParceria = parceria ->
                (parceiroId == null || parceria.getParceiro().getId().equals(parceiroId))
                && (area == null || parceirosDasOportunidades.contains(parceria.getParceiro().getId()))
                && dentroDoPeriodo(parceria.getDataCriacao(), inicioDataHora, fimDataHoraExclusivo);
        List<Parceria> parcerias = parceriaRepository.findAll().stream().filter(filtroParceria).toList();
        Set<UUID> idsParcerias = parcerias.stream().map(Parceria::getId).collect(Collectors.toSet());
        Set<UUID> idsProjetos = projetoRepository.findAll().stream()
                .filter(projeto -> idsParcerias.contains(projeto.getParceria().getId()))
                .map(Projeto::getId)
                .collect(Collectors.toSet());

        Map<String, Long> status = parcerias.stream()
                .collect(Collectors.groupingBy(Parceria::getStatus, Collectors.counting()));
        BigDecimal investido = lancamentoRepository.findAll().stream()
                .filter(lancamento -> idsParcerias.contains(lancamento.getParceria().getId()))
                .filter(lancamento -> lancamento.getTipo() == TipoLancamentoFinanceiro.DESPESA)
                .filter(lancamento -> dentroDoPeriodo(lancamento.getDataLancamento(), inicio, fim))
                .map(LancamentoFinanceiroParceria::getValor)
                .reduce(ZERO, BigDecimal::add);

        List<String> beneficios = oportunidades.stream()
                .map(Oportunidade::getBeneficiosEsperados)
                .filter(beneficio -> beneficio != null && !beneficio.isBlank())
                .distinct()
                .toList();

        List<DashboardIndicadorDTO> indicadores = indicadorRepository.findAll().stream()
                .filter(indicador -> (indicador.getParceria() != null
                        && idsParcerias.contains(indicador.getParceria().getId()))
                        || (indicador.getProjeto() != null && idsProjetos.contains(indicador.getProjeto().getId())))
                .map(this::resumirIndicador)
                .toList();

        return new DashboardResumoDTO(parcerias.size(), status, investido, beneficios, indicadores);
    }

    private DashboardIndicadorDTO resumirIndicador(Indicador indicador) {
        LocalDate hoje = LocalDate.now();
        List<MetaIndicador> metas = metaRepository.findByIndicadorIdOrderByDataInicioDesc(indicador.getId());
        MetaIndicador meta = metas.stream()
                .filter(item -> !item.getDataInicio().isAfter(hoje) && !item.getDataFim().isBefore(hoje))
                .findFirst()
                .orElse(metas.stream().findFirst().orElse(null));

        BigDecimal atual = indicador.getValorApurado();
        BigDecimal alvo = meta == null ? null : meta.getValorAlvo();
        BigDecimal percentual = atual == null || alvo == null || alvo.compareTo(BigDecimal.ZERO) == 0
                ? null
                : atual.multiply(BigDecimal.valueOf(100)).divide(alvo, 2, RoundingMode.HALF_UP);

        return new DashboardIndicadorDTO(indicador.getId(), indicador.getNome(), indicador.getUnidade(),
                atual, alvo, percentual);
    }

    private boolean dentroDoPeriodo(LocalDateTime data, LocalDateTime inicio, LocalDateTime fimExclusivo) {
        return data != null
                && (inicio == null || !data.isBefore(inicio))
                && (fimExclusivo == null || data.isBefore(fimExclusivo));
    }

    private boolean dentroDoPeriodo(LocalDate data, LocalDate inicio, LocalDate fim) {
        return data != null
                && (inicio == null || !data.isBefore(inicio))
                && (fim == null || !data.isAfter(fim));
    }
}
