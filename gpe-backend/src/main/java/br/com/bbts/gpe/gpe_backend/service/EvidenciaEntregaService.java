package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.EvidenciaEntrega;
import br.com.bbts.gpe.gpe_backend.domain.model.PlanoEntrega;
import br.com.bbts.gpe.gpe_backend.domain.repository.EvidenciaEntregaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.PlanoEntregaRepository;
import br.com.bbts.gpe.gpe_backend.dto.EvidenciaEntregaDTO;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class EvidenciaEntregaService {
    private final EvidenciaEntregaRepository evidenciaRepository;
    private final PlanoEntregaRepository entregaRepository;
    private final ArquivoDocumentoStorageService storageService;
    private final AuditoriaService auditoriaService;

    public EvidenciaEntregaService(EvidenciaEntregaRepository evidenciaRepository,
                                   PlanoEntregaRepository entregaRepository,
                                   ArquivoDocumentoStorageService storageService,
                                   AuditoriaService auditoriaService) {
        this.evidenciaRepository = evidenciaRepository;
        this.entregaRepository = entregaRepository;
        this.storageService = storageService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<EvidenciaEntregaDTO> listar(UUID entregaId) {
        buscarEntrega(entregaId);
        return evidenciaRepository.findByEntregaIdOrderByDataCriacaoDesc(entregaId).stream()
                .map(this::toDTO).toList();
    }

    @Transactional
    public EvidenciaEntregaDTO criar(UUID entregaId, MultipartFile arquivo) {
        PlanoEntrega entrega = buscarEntrega(entregaId);
        UUID id = UUID.randomUUID();
        ArquivoDocumentoStorageService.StoredFile armazenado = storageService.store(id, 1, arquivo);
        try {
            EvidenciaEntrega salvo = evidenciaRepository.save(EvidenciaEntrega.builder()
                    .id(id)
                    .entrega(entrega)
                    .nomeOriginal(armazenado.originalName())
                    .caminhoArmazenado(armazenado.path())
                    .tipoConteudo(armazenado.contentType())
                    .tamanhoBytes(armazenado.size())
                    .hashSha256(armazenado.sha256())
                    .build());
            auditoriaService.registrar("CREATE", "EvidenciaEntrega", salvo.getId(), null, salvo, null);
            return toDTO(salvo);
        } catch (RuntimeException exception) {
            storageService.delete(armazenado.path());
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public Download buscarArquivo(UUID id) {
        EvidenciaEntrega evidencia = buscarEvidencia(id);
        auditoriaService.registrar("DOWNLOAD", "EvidenciaEntrega", id, null, evidencia, null);
        return new Download(storageService.load(evidencia.getCaminhoArmazenado()), evidencia.getNomeOriginal(),
                evidencia.getTipoConteudo());
    }

    @Transactional
    public void excluir(UUID id) {
        EvidenciaEntrega evidencia = buscarEvidencia(id);
        evidenciaRepository.delete(evidencia);
        storageService.delete(evidencia.getCaminhoArmazenado());
        auditoriaService.registrar("DELETE", "EvidenciaEntrega", id, evidencia, null, null);
    }

    private PlanoEntrega buscarEntrega(UUID id) {
        return entregaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entrega não encontrada: " + id));
    }

    private EvidenciaEntrega buscarEvidencia(UUID id) {
        return evidenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evidência não encontrada: " + id));
    }

    private EvidenciaEntregaDTO toDTO(EvidenciaEntrega evidencia) {
        return new EvidenciaEntregaDTO(evidencia.getId(), evidencia.getEntrega().getId(), evidencia.getNomeOriginal(),
                evidencia.getTipoConteudo(), evidencia.getTamanhoBytes(), evidencia.getDataCriacao());
    }

    public record Download(Resource resource, String nomeOriginal, String tipoConteudo) {
    }
}
