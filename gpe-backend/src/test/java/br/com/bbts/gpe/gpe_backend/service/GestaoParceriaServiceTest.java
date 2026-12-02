package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.LancamentoFinanceiroParceria;
import br.com.bbts.gpe.gpe_backend.domain.model.OrcamentoParceria;
import br.com.bbts.gpe.gpe_backend.domain.model.Parceria;
import br.com.bbts.gpe.gpe_backend.domain.model.RiscoParceria;
import br.com.bbts.gpe.gpe_backend.domain.model.TipoLancamentoFinanceiro;
import br.com.bbts.gpe.gpe_backend.domain.repository.*;
import br.com.bbts.gpe.gpe_backend.dto.RiscoParceriaRequestDTO;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestaoParceriaServiceTest {
    @Mock private ParceriaRepository parceriaRepository;
    @Mock private RiscoParceriaRepository riscoRepository;
    @Mock private AcaoMitigacaoRepository acaoRepository;
    @Mock private OrcamentoParceriaRepository orcamentoRepository;
    @Mock private LancamentoFinanceiroParceriaRepository lancamentoRepository;
    @Mock private AuditoriaService auditoriaService;
    @InjectMocks private GestaoParceriaService service;

    @Test
    void consolidatesBudgetRevenueExpensesAndRemainingBalance() {
        UUID partnershipId = UUID.randomUUID();
        Parceria partnership = Parceria.builder().id(partnershipId).nome("Parceria teste").build();
        when(parceriaRepository.findById(partnershipId)).thenReturn(Optional.of(partnership));
        when(orcamentoRepository.findByParceriaId(partnershipId)).thenReturn(Optional.of(
                OrcamentoParceria.builder().parceria(partnership).valorOrcado(new BigDecimal("2000.00")).build()));
        when(lancamentoRepository.findByParceriaIdOrderByDataLancamentoDesc(partnershipId))
                .thenReturn(List.of(
                        LancamentoFinanceiroParceria.builder().parceria(partnership)
                                .descricao("Repasse").valor(new BigDecimal("500.00"))
                                .tipo(TipoLancamentoFinanceiro.RECEITA).dataLancamento(LocalDate.of(2026, 2, 1)).build(),
                        LancamentoFinanceiroParceria.builder().parceria(partnership)
                                .descricao("Aquisição").valor(new BigDecimal("725.50"))
                                .tipo(TipoLancamentoFinanceiro.DESPESA).dataLancamento(LocalDate.of(2026, 2, 2)).build(),
                        LancamentoFinanceiroParceria.builder().parceria(partnership)
                                .descricao("Serviço").valor(new BigDecimal("1000.00"))
                                .tipo(TipoLancamentoFinanceiro.DESPESA).dataLancamento(LocalDate.of(2026, 2, 3)).build()));

        var result = service.obterPrestacaoContas(partnershipId);

        assertEquals("Parceria teste", result.parceriaNome());
        assertEquals(new BigDecimal("2000.00"), result.valorOrcado());
        assertEquals(new BigDecimal("500.00"), result.totalReceitas());
        assertEquals(new BigDecimal("1725.50"), result.valorExecutado());
        assertEquals(new BigDecimal("274.50"), result.saldo());
        assertEquals(3, result.lancamentos().size());
    }

    @Test
    void rejectsUnknownPartnershipWhenLoadingBudget() {
        UUID partnershipId = UUID.randomUUID();
        when(parceriaRepository.findById(partnershipId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.obterOrcamento(partnershipId));
        verify(orcamentoRepository, never()).save(any());
    }

    @Test
    void returnsRiskScoreAndCriticalityDerivedFromTheMatrix() {
        UUID partnershipId = UUID.randomUUID();
        UUID riskId = UUID.randomUUID();
        Parceria partnership = Parceria.builder().id(partnershipId).nome("Parceria teste").build();
        RiscoParceria risk = RiscoParceria.builder().id(riskId).parceria(partnership)
                .descricao("Interrupção").responsavel("Equipe").probabilidade(5).impacto(4).build();
        when(parceriaRepository.findById(partnershipId)).thenReturn(Optional.of(partnership));
        when(riscoRepository.findByParceriaIdOrderByDataCriacaoDesc(partnershipId)).thenReturn(List.of(risk));
        when(acaoRepository.findByRiscoIdOrderByPrazoAsc(riskId)).thenReturn(List.of());

        var result = service.listarRiscos(partnershipId).getFirst();

        assertEquals(20, result.pontuacao());
        assertEquals("CRITICA", result.criticidade().name());
        assertEquals("Equipe", result.responsavel());
    }

    @Test
    void cannotUpdateRiskThroughAnotherPartnership() {
        UUID partnershipId = UUID.randomUUID();
        UUID riskId = UUID.randomUUID();
        when(parceriaRepository.findById(partnershipId))
                .thenReturn(Optional.of(Parceria.builder().id(partnershipId).build()));
        when(riscoRepository.findByIdAndParceriaId(riskId, partnershipId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.atualizarRisco(partnershipId, riskId,
                new RiscoParceriaRequestDTO("Descrição", "Responsável", 2, 3)));
        verify(riscoRepository, never()).save(any());
    }
}
