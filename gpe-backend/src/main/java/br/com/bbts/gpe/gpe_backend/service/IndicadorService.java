package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.Indicador;
import br.com.bbts.gpe.gpe_backend.domain.repository.IndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.MedicaoIndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ParceriaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ProjetoRepository;
import br.com.bbts.gpe.gpe_backend.dto.IndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.IndicadorRequestDTO;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class IndicadorService {
    private final IndicadorRepository indicadorRepository;
    private final ParceriaRepository parceriaRepository;
    private final ProjetoRepository projetoRepository;
    private final MedicaoIndicadorRepository medicaoRepository;
    private final AuditoriaService auditoriaService;

    public IndicadorService(IndicadorRepository indicadorRepository, ParceriaRepository parceriaRepository,
                            ProjetoRepository projetoRepository, MedicaoIndicadorRepository medicaoRepository,
                            AuditoriaService auditoriaService) {
        this.indicadorRepository = indicadorRepository;
        this.parceriaRepository = parceriaRepository;
        this.projetoRepository = projetoRepository;
        this.medicaoRepository = medicaoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<IndicadorDTO> listar(UUID parceriaId, UUID projetoId) {
        if (parceriaId != null && projetoId != null) {
            throw new BusinessException("Informe parceriaId ou projetoId, não ambos");
        }
        List<Indicador> indicadores = parceriaId != null
                ? indicadorRepository.findByParceriaIdOrderByDataCriacaoDesc(parceriaId)
                : projetoId != null ? indicadorRepository.findByProjetoIdOrderByDataCriacaoDesc(projetoId)
                : indicadorRepository.findAllByOrderByDataCriacaoDesc();
        return indicadores.stream().map(this::toDTO).toList();
    }

    @Transactional
    public IndicadorDTO criar(IndicadorRequestDTO request) {
        validarVinculo(request);
        Indicador indicador = new Indicador();
        aplicar(indicador, request);
        indicador.setValorApurado(null);
        Indicador salvo = indicadorRepository.save(indicador);
        auditoriaService.registrar("CREATE", "Indicador", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public IndicadorDTO atualizar(UUID id, IndicadorRequestDTO request) {
        validarVinculo(request);
        Indicador indicador = buscar(id);
        aplicar(indicador, request);
        recalcular(indicador);
        Indicador salvo = indicadorRepository.save(indicador);
        auditoriaService.registrar("UPDATE", "Indicador", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluir(UUID id) {
        Indicador indicador = buscar(id);
        indicadorRepository.delete(indicador);
        auditoriaService.registrar("DELETE", "Indicador", id, indicador, null, null);
    }

    @Transactional(readOnly = true)
    public Indicador buscar(UUID id) {
        return indicadorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Indicador não encontrado: " + id));
    }

    private void validarVinculo(IndicadorRequestDTO request) {
        if ((request.parceriaId() == null) == (request.projetoId() == null)) {
            throw new BusinessException("O indicador deve estar associado a uma parceria ou a um projeto");
        }
        if (request.parceriaId() != null && !parceriaRepository.existsById(request.parceriaId())) {
            throw new ResourceNotFoundException("Parceria não encontrada: " + request.parceriaId());
        }
        if (request.projetoId() != null && !projetoRepository.existsById(request.projetoId())) {
            throw new ResourceNotFoundException("Projeto não encontrado: " + request.projetoId());
        }
    }

    private void aplicar(Indicador indicador, IndicadorRequestDTO request) {
        indicador.setParceria(request.parceriaId() == null ? null : parceriaRepository.getReferenceById(request.parceriaId()));
        indicador.setProjeto(request.projetoId() == null ? null : projetoRepository.getReferenceById(request.projetoId()));
        indicador.setNome(request.nome().trim());
        indicador.setDescricao(request.descricao() == null || request.descricao().isBlank() ? null : request.descricao().trim());
        indicador.setUnidade(request.unidade().trim());
        indicador.setOperacaoApuracao(request.operacaoApuracao().replace("É", "E"));
    }

    @Transactional
    public void recalcular(Indicador indicador) {
        List<br.com.bbts.gpe.gpe_backend.domain.model.MedicaoIndicador> medicoes =
                medicaoRepository.findByIndicadorIdOrderByDataMedicaoDesc(indicador.getId());
        if (medicoes.isEmpty()) {
            indicador.setValorApurado(null);
            return;
        }
        indicador.setValorApurado(switch (indicador.getOperacaoApuracao()) {
            case "SOMA" -> medicoes.stream().map(item -> item.getValor()).reduce(BigDecimal.ZERO, BigDecimal::add);
            case "MEDIA" -> medicoes.stream().map(item -> item.getValor()).reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(medicoes.size()), 4, RoundingMode.HALF_UP);
            case "CONTAGEM" -> BigDecimal.valueOf(medicoes.size());
            default -> throw new IllegalStateException("Operação de apuração inválida");
        });
    }

    private IndicadorDTO toDTO(Indicador indicador) {
        return new IndicadorDTO(indicador.getId(),
                indicador.getParceria() == null ? null : indicador.getParceria().getId(),
                indicador.getProjeto() == null ? null : indicador.getProjeto().getId(),
                indicador.getNome(), indicador.getDescricao(), indicador.getUnidade(), indicador.getOperacaoApuracao(),
                indicador.getValorApurado(), indicador.getDataCriacao());
    }
}
