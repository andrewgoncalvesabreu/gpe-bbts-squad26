package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.MetaIndicador;
import br.com.bbts.gpe.gpe_backend.domain.repository.MetaIndicadorRepository;
import br.com.bbts.gpe.gpe_backend.dto.MetaIndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.MetaIndicadorRequestDTO;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MetaIndicadorService {
    private final MetaIndicadorRepository metaRepository;
    private final IndicadorService indicadorService;
    private final AuditoriaService auditoriaService;

    public MetaIndicadorService(MetaIndicadorRepository metaRepository, IndicadorService indicadorService, AuditoriaService auditoriaService) {
        this.metaRepository = metaRepository;
        this.indicadorService = indicadorService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<MetaIndicadorDTO> listar(UUID indicadorId) {
        indicadorService.buscar(indicadorId);
        return metaRepository.findByIndicadorIdOrderByDataInicioDesc(indicadorId).stream().map(this::toDTO).toList();
    }

    @Transactional
    public MetaIndicadorDTO criar(UUID indicadorId, MetaIndicadorRequestDTO request) {
        validar(request);
        MetaIndicador meta = new MetaIndicador();
        meta.setIndicador(indicadorService.buscar(indicadorId));
        aplicar(meta, request);
        MetaIndicador salvo = metaRepository.save(meta);
        auditoriaService.registrar("CREATE", "MetaIndicador", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public MetaIndicadorDTO atualizar(UUID indicadorId, UUID metaId, MetaIndicadorRequestDTO request) {
        validar(request);
        indicadorService.buscar(indicadorId);
        MetaIndicador meta = buscar(metaId);
        if (!meta.getIndicador().getId().equals(indicadorId)) {
            throw new ResourceNotFoundException("Meta não encontrada para o indicador informado");
        }
        aplicar(meta, request);
        MetaIndicador salvo = metaRepository.save(meta);
        auditoriaService.registrar("UPDATE", "MetaIndicador", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluir(UUID indicadorId, UUID metaId) {
        indicadorService.buscar(indicadorId);
        MetaIndicador meta = buscar(metaId);
        if (!meta.getIndicador().getId().equals(indicadorId)) {
            throw new ResourceNotFoundException("Meta não encontrada para o indicador informado");
        }
        metaRepository.delete(meta);
        auditoriaService.registrar("DELETE", "MetaIndicador", metaId, meta, null, null);
    }

    private void validar(MetaIndicadorRequestDTO request) {
        if (request.dataFim().isBefore(request.dataInicio())) {
            throw new BusinessException("A data final da meta não pode ser anterior à data inicial");
        }
    }

    private void aplicar(MetaIndicador meta, MetaIndicadorRequestDTO request) {
        meta.setNome(request.nome().trim());
        meta.setValorAlvo(request.valorAlvo());
        meta.setDataInicio(request.dataInicio());
        meta.setDataFim(request.dataFim());
    }

    private MetaIndicador buscar(UUID id) {
        return metaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meta não encontrada: " + id));
    }

    private MetaIndicadorDTO toDTO(MetaIndicador meta) {
        return new MetaIndicadorDTO(meta.getId(), meta.getIndicador().getId(), meta.getNome(),
                meta.getValorAlvo(), meta.getDataInicio(), meta.getDataFim());
    }
}
