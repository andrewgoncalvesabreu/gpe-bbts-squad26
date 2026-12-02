package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.*;
import br.com.bbts.gpe.gpe_backend.domain.repository.*;
import br.com.bbts.gpe.gpe_backend.dto.*;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class GestaoParceriaService {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    private final ParceriaRepository parceriaRepository;
    private final RiscoParceriaRepository riscoRepository;
    private final AcaoMitigacaoRepository acaoRepository;
    private final OrcamentoParceriaRepository orcamentoRepository;
    private final LancamentoFinanceiroParceriaRepository lancamentoRepository;
    private final AuditoriaService auditoriaService;

    public GestaoParceriaService(
            ParceriaRepository parceriaRepository,
            RiscoParceriaRepository riscoRepository,
            AcaoMitigacaoRepository acaoRepository,
            OrcamentoParceriaRepository orcamentoRepository,
            LancamentoFinanceiroParceriaRepository lancamentoRepository,
            AuditoriaService auditoriaService) {
        this.parceriaRepository = parceriaRepository;
        this.riscoRepository = riscoRepository;
        this.acaoRepository = acaoRepository;
        this.orcamentoRepository = orcamentoRepository;
        this.lancamentoRepository = lancamentoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<RiscoParceriaDTO> listarRiscos(UUID parceriaId) {
        buscarParceria(parceriaId);
        return riscoRepository.findByParceriaIdOrderByDataCriacaoDesc(parceriaId).stream()
                .map(this::toDTO).toList();
    }

    @Transactional
    public RiscoParceriaDTO criarRisco(UUID parceriaId, RiscoParceriaRequestDTO request) {
        RiscoParceria risco = new RiscoParceria();
        risco.setParceria(buscarParceria(parceriaId));
        aplicar(risco, request);
        RiscoParceria salvo = riscoRepository.save(risco);
        auditoriaService.registrar("CREATE", "RiscoParceria", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public RiscoParceriaDTO atualizarRisco(UUID parceriaId, UUID riscoId, RiscoParceriaRequestDTO request) {
        RiscoParceria risco = buscarRisco(parceriaId, riscoId);
        aplicar(risco, request);
        RiscoParceria salvo = riscoRepository.save(risco);
        auditoriaService.registrar("UPDATE", "RiscoParceria", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluirRisco(UUID parceriaId, UUID riscoId) {
        RiscoParceria risco = buscarRisco(parceriaId, riscoId);
        riscoRepository.delete(risco);
        auditoriaService.registrar("DELETE", "RiscoParceria", riscoId, risco, null, null);
    }

    @Transactional
    public AcaoMitigacaoDTO criarAcao(UUID parceriaId, UUID riscoId, AcaoMitigacaoRequestDTO request) {
        AcaoMitigacao acao = new AcaoMitigacao();
        acao.setRisco(buscarRisco(parceriaId, riscoId));
        aplicar(acao, request);
        AcaoMitigacao salvo = acaoRepository.save(acao);
        auditoriaService.registrar("CREATE", "AcaoMitigacao", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public AcaoMitigacaoDTO atualizarAcao(
            UUID parceriaId, UUID riscoId, UUID acaoId, AcaoMitigacaoRequestDTO request) {
        buscarRisco(parceriaId, riscoId);
        AcaoMitigacao acao = acaoRepository.findByIdAndRiscoId(acaoId, riscoId)
                .orElseThrow(() -> new ResourceNotFoundException("Ação de mitigação não encontrada: " + acaoId));
        aplicar(acao, request);
        AcaoMitigacao salvo = acaoRepository.save(acao);
        auditoriaService.registrar("UPDATE", "AcaoMitigacao", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluirAcao(UUID parceriaId, UUID riscoId, UUID acaoId) {
        buscarRisco(parceriaId, riscoId);
        AcaoMitigacao acao = acaoRepository.findByIdAndRiscoId(acaoId, riscoId)
                .orElseThrow(() -> new ResourceNotFoundException("Ação de mitigação não encontrada: " + acaoId));
        acaoRepository.delete(acao);
        auditoriaService.registrar("DELETE", "AcaoMitigacao", acaoId, acao, null, null);
    }

    @Transactional(readOnly = true)
    public List<LancamentoFinanceiroDTO> listarLancamentos(UUID parceriaId) {
        buscarParceria(parceriaId);
        return lancamentoRepository.findByParceriaIdOrderByDataLancamentoDesc(parceriaId).stream()
                .map(this::toDTO).toList();
    }

    @Transactional
    public LancamentoFinanceiroDTO criarLancamento(UUID parceriaId, LancamentoFinanceiroRequestDTO request) {
        LancamentoFinanceiroParceria lancamento = new LancamentoFinanceiroParceria();
        lancamento.setParceria(buscarParceria(parceriaId));
        aplicar(lancamento, request);
        LancamentoFinanceiroParceria salvo = lancamentoRepository.save(lancamento);
        auditoriaService.registrar("CREATE", "LancamentoFinanceiroParceria", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public LancamentoFinanceiroDTO atualizarLancamento(
            UUID parceriaId, UUID lancamentoId, LancamentoFinanceiroRequestDTO request) {
        LancamentoFinanceiroParceria lancamento = buscarLancamento(parceriaId, lancamentoId);
        aplicar(lancamento, request);
        LancamentoFinanceiroParceria salvo = lancamentoRepository.save(lancamento);
        auditoriaService.registrar("UPDATE", "LancamentoFinanceiroParceria", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluirLancamento(UUID parceriaId, UUID lancamentoId) {
        LancamentoFinanceiroParceria lancamento = buscarLancamento(parceriaId, lancamentoId);
        lancamentoRepository.delete(lancamento);
        auditoriaService.registrar("DELETE", "LancamentoFinanceiroParceria", lancamentoId, lancamento, null, null);
    }

    @Transactional
    public OrcamentoParceriaDTO salvarOrcamento(UUID parceriaId, OrcamentoParceriaRequestDTO request) {
        Parceria parceria = buscarParceria(parceriaId);
        OrcamentoParceria orcamento = orcamentoRepository.findByParceriaId(parceriaId)
                .orElseGet(() -> OrcamentoParceria.builder().parceria(parceria).build());
        orcamento.setValorOrcado(request.valorOrcado());
        OrcamentoParceria salvo = orcamentoRepository.save(orcamento);
        auditoriaService.registrar("UPDATE", "OrcamentoParceria", salvo.getId(), null, salvo, null);
        return toOrcamentoDTO(salvo, parceriaId);
    }

    @Transactional(readOnly = true)
    public OrcamentoParceriaDTO obterOrcamento(UUID parceriaId) {
        buscarParceria(parceriaId);
        return orcamentoRepository.findByParceriaId(parceriaId)
                .map(orcamento -> toOrcamentoDTO(orcamento, parceriaId))
                .orElseGet(() -> toOrcamentoDTO(null, parceriaId));
    }

    @Transactional(readOnly = true)
    public PrestacaoContasDTO obterPrestacaoContas(UUID parceriaId) {
        Parceria parceria = buscarParceria(parceriaId);
        BigDecimal orcado = orcamentoRepository.findByParceriaId(parceriaId)
                .map(OrcamentoParceria::getValorOrcado).orElse(ZERO);
        List<LancamentoFinanceiroDTO> lancamentos = lancamentoRepository
                .findByParceriaIdOrderByDataLancamentoDesc(parceriaId).stream().map(this::toDTO).toList();
        BigDecimal receitas = total(lancamentos, TipoLancamentoFinanceiro.RECEITA);
        BigDecimal executado = total(lancamentos, TipoLancamentoFinanceiro.DESPESA);
        return new PrestacaoContasDTO(parceriaId, parceria.getNome(), orcado, receitas, executado,
                orcado.subtract(executado), lancamentos);
    }

    private BigDecimal total(List<LancamentoFinanceiroDTO> lancamentos, TipoLancamentoFinanceiro tipo) {
        return lancamentos.stream().filter(item -> item.tipo() == tipo)
                .map(LancamentoFinanceiroDTO::valor).reduce(ZERO, BigDecimal::add);
    }

    private OrcamentoParceriaDTO toOrcamentoDTO(OrcamentoParceria orcamento, UUID parceriaId) {
        BigDecimal orcado = orcamento == null ? ZERO : orcamento.getValorOrcado();
        BigDecimal executado = total(lancamentoRepository
                .findByParceriaIdOrderByDataLancamentoDesc(parceriaId).stream().map(this::toDTO).toList(),
                TipoLancamentoFinanceiro.DESPESA);
        return new OrcamentoParceriaDTO(parceriaId, orcado, executado, orcado.subtract(executado),
                orcamento == null ? null : orcamento.getDataAtualizacao());
    }

    private RiscoParceriaDTO toDTO(RiscoParceria risco) {
        int pontuacao = risco.getProbabilidade() * risco.getImpacto();
        List<AcaoMitigacaoDTO> acoes = acaoRepository.findByRiscoIdOrderByPrazoAsc(risco.getId()).stream()
                .map(this::toDTO).toList();
        return new RiscoParceriaDTO(risco.getId(), risco.getParceria().getId(), risco.getDescricao(),
                risco.getResponsavel(), risco.getProbabilidade(), risco.getImpacto(), pontuacao,
                CriticidadeRisco.dePontuacao(pontuacao), risco.getDataCriacao(), acoes);
    }

    private AcaoMitigacaoDTO toDTO(AcaoMitigacao acao) {
        return new AcaoMitigacaoDTO(acao.getId(), acao.getRisco().getId(), acao.getDescricao(),
                acao.getResponsavel(), acao.getPrazo(), acao.getStatus());
    }

    private LancamentoFinanceiroDTO toDTO(LancamentoFinanceiroParceria lancamento) {
        return new LancamentoFinanceiroDTO(lancamento.getId(), lancamento.getParceria().getId(),
                lancamento.getDescricao(), lancamento.getValor(), lancamento.getTipo(),
                lancamento.getDataLancamento());
    }

    private void aplicar(RiscoParceria risco, RiscoParceriaRequestDTO request) {
        risco.setDescricao(request.descricao().trim());
        risco.setResponsavel(request.responsavel().trim());
        risco.setProbabilidade(request.probabilidade());
        risco.setImpacto(request.impacto());
    }

    private void aplicar(AcaoMitigacao acao, AcaoMitigacaoRequestDTO request) {
        acao.setDescricao(request.descricao().trim());
        acao.setResponsavel(request.responsavel().trim());
        acao.setPrazo(request.prazo());
        acao.setStatus(request.status());
    }

    private void aplicar(LancamentoFinanceiroParceria lancamento, LancamentoFinanceiroRequestDTO request) {
        lancamento.setDescricao(request.descricao().trim());
        lancamento.setValor(request.valor());
        lancamento.setTipo(request.tipo());
        lancamento.setDataLancamento(request.dataLancamento());
    }

    private Parceria buscarParceria(UUID parceriaId) {
        return parceriaRepository.findById(parceriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Parceria não encontrada: " + parceriaId));
    }

    private RiscoParceria buscarRisco(UUID parceriaId, UUID riscoId) {
        buscarParceria(parceriaId);
        return riscoRepository.findByIdAndParceriaId(riscoId, parceriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Risco não encontrado: " + riscoId));
    }

    private LancamentoFinanceiroParceria buscarLancamento(UUID parceriaId, UUID lancamentoId) {
        buscarParceria(parceriaId);
        return lancamentoRepository.findByIdAndParceriaId(lancamentoId, parceriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Lançamento financeiro não encontrado: " + lancamentoId));
    }
}
