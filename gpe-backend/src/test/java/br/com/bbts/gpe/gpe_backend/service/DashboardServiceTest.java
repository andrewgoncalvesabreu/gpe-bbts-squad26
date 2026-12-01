package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.repository.IndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.LancamentoFinanceiroParceriaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.MetaIndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.OportunidadeRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ParceriaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ProjetoRepository;
import br.com.bbts.gpe.gpe_backend.domain.model.Indicador;
import br.com.bbts.gpe.gpe_backend.domain.model.LancamentoFinanceiroParceria;
import br.com.bbts.gpe.gpe_backend.domain.model.MetaIndicador;
import br.com.bbts.gpe.gpe_backend.domain.model.Oportunidade;
import br.com.bbts.gpe.gpe_backend.domain.model.Parceria;
import br.com.bbts.gpe.gpe_backend.domain.model.Parceiro;
import br.com.bbts.gpe.gpe_backend.domain.model.TipoLancamentoFinanceiro;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceTest {
    private ParceriaRepository parceriaRepository;
    private ProjetoRepository projetoRepository;
    private IndicadorRepository indicadorRepository;
    private MetaIndicadorRepository metaRepository;
    private LancamentoFinanceiroParceriaRepository lancamentoRepository;
    private OportunidadeRepository oportunidadeRepository;
    private DashboardService service;

    @BeforeEach
    void setUp() {
        parceriaRepository = mock(ParceriaRepository.class);
        projetoRepository = mock(ProjetoRepository.class);
        indicadorRepository = mock(IndicadorRepository.class);
        metaRepository = mock(MetaIndicadorRepository.class);
        lancamentoRepository = mock(LancamentoFinanceiroParceriaRepository.class);
        oportunidadeRepository = mock(OportunidadeRepository.class);
        service = new DashboardService(parceriaRepository, projetoRepository, indicadorRepository,
                metaRepository, lancamentoRepository, oportunidadeRepository);
    }

    @Test
    void returnsEmptySummaryWhenThereAreNoRecords() {
        when(oportunidadeRepository.findAll()).thenReturn(List.of());
        when(parceriaRepository.findAll()).thenReturn(List.of());
        when(projetoRepository.findAll()).thenReturn(List.of());
        when(lancamentoRepository.findAll()).thenReturn(List.of());
        when(indicadorRepository.findAll()).thenReturn(List.of());

        var result = service.consultar(null, null, null, null);

        assertEquals(0, result.quantidadeParcerias());
        assertEquals(0, result.totalInvestido().compareTo(java.math.BigDecimal.ZERO));
        assertEquals(List.of(), result.beneficiosEsperados());
    }

    @Test
    void rejectsInvertedDateRange() {
        assertThrows(BusinessException.class,
                () -> service.consultar(null, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1), null));
    }

    @Test
    void aggregatesPartnershipsFinancialRecordsBenefitsAndIndicatorProgress() {
        UUID partnershipId = UUID.randomUUID();
        UUID partnerId = UUID.randomUUID();
        UUID indicatorId = UUID.randomUUID();
        Parceiro partner = Parceiro.builder().id(partnerId).build();
        Parceria partnership = Parceria.builder()
                .id(partnershipId)
                .parceiro(partner)
                .status("ATIVA")
                .dataCriacao(LocalDateTime.now())
                .build();
        Oportunidade opportunity = Oportunidade.builder()
                .id(UUID.randomUUID())
                .parceiro(partner)
                .areaDemandante("Tecnologia")
                .beneficiosEsperados("Automação de processos")
                .dataCriacao(LocalDateTime.now())
                .build();
        LancamentoFinanceiroParceria expense = LancamentoFinanceiroParceria.builder()
                .parceria(partnership)
                .tipo(TipoLancamentoFinanceiro.DESPESA)
                .valor(new BigDecimal("125.50"))
                .dataLancamento(LocalDate.now())
                .build();
        Indicador indicator = Indicador.builder()
                .id(indicatorId)
                .parceria(partnership)
                .nome("Entregas")
                .unidade("un")
                .valorApurado(new BigDecimal("8"))
                .build();
        MetaIndicador target = MetaIndicador.builder()
                .indicador(indicator)
                .nome("Meta anual")
                .valorAlvo(new BigDecimal("10"))
                .dataInicio(LocalDate.now().minusDays(1))
                .dataFim(LocalDate.now().plusDays(1))
                .build();

        when(oportunidadeRepository.findAll()).thenReturn(List.of(opportunity));
        when(parceriaRepository.findAll()).thenReturn(List.of(partnership));
        when(projetoRepository.findAll()).thenReturn(List.of());
        when(lancamentoRepository.findAll()).thenReturn(List.of(expense));
        when(indicadorRepository.findAll()).thenReturn(List.of(indicator));
        when(metaRepository.findByIndicadorIdOrderByDataInicioDesc(indicatorId)).thenReturn(List.of(target));

        var result = service.consultar(null, null, null, null);

        assertEquals(1, result.quantidadeParcerias());
        assertEquals(1L, result.parceriasPorStatus().get("ATIVA"));
        assertEquals(0, result.totalInvestido().compareTo(new BigDecimal("125.50")));
        assertEquals(List.of("Automação de processos"), result.beneficiosEsperados());
        assertEquals(0, result.indicadores().getFirst().percentualAtingimento().compareTo(new BigDecimal("80.00")));
    }
}
