package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.Indicador;
import br.com.bbts.gpe.gpe_backend.domain.model.MedicaoIndicador;
import br.com.bbts.gpe.gpe_backend.domain.repository.MedicaoIndicadorRepository;
import br.com.bbts.gpe.gpe_backend.dto.MedicaoIndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.MedicaoIndicadorRequestDTO;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MedicaoIndicadorService {
    private final MedicaoIndicadorRepository medicaoRepository;
    private final IndicadorService indicadorService;
    private final AuditoriaService auditoriaService;

    public MedicaoIndicadorService(MedicaoIndicadorRepository medicaoRepository, IndicadorService indicadorService, AuditoriaService auditoriaService) {
        this.medicaoRepository = medicaoRepository;
        this.indicadorService = indicadorService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<MedicaoIndicadorDTO> listar(UUID indicadorId) {
        indicadorService.buscar(indicadorId);
        return medicaoRepository.findByIndicadorIdOrderByDataMedicaoDesc(indicadorId).stream().map(this::toDTO).toList();
    }

    @Transactional
    public MedicaoIndicadorDTO criar(UUID indicadorId, MedicaoIndicadorRequestDTO request) {
        Indicador indicador = indicadorService.buscar(indicadorId);
        MedicaoIndicador medicao = new MedicaoIndicador();
        medicao.setIndicador(indicador);
        aplicar(medicao, request);
        MedicaoIndicador salvo = medicaoRepository.save(medicao);
        indicadorService.recalcular(indicador);
        auditoriaService.registrar("CREATE", "MedicaoIndicador", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public MedicaoIndicadorDTO atualizar(UUID indicadorId, UUID medicaoId, MedicaoIndicadorRequestDTO request) {
        Indicador indicador = indicadorService.buscar(indicadorId);
        MedicaoIndicador medicao = buscar(medicaoId);
        validarProprietario(indicadorId, medicao);
        aplicar(medicao, request);
        MedicaoIndicador salvo = medicaoRepository.save(medicao);
        indicadorService.recalcular(indicador);
        auditoriaService.registrar("UPDATE", "MedicaoIndicador", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluir(UUID indicadorId, UUID medicaoId) {
        Indicador indicador = indicadorService.buscar(indicadorId);
        MedicaoIndicador medicao = buscar(medicaoId);
        validarProprietario(indicadorId, medicao);
        medicaoRepository.delete(medicao);
        indicadorService.recalcular(indicador);
        auditoriaService.registrar("DELETE", "MedicaoIndicador", medicaoId, medicao, null, null);
    }

    private void aplicar(MedicaoIndicador medicao, MedicaoIndicadorRequestDTO request) {
        medicao.setValor(request.valor());
        medicao.setDataMedicao(request.dataMedicao());
        medicao.setObservacao(request.observacao() == null || request.observacao().isBlank()
                ? null : request.observacao().trim());
    }

    private MedicaoIndicador buscar(UUID id) {
        return medicaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medição não encontrada: " + id));
    }

    private void validarProprietario(UUID indicadorId, MedicaoIndicador medicao) {
        if (!medicao.getIndicador().getId().equals(indicadorId)) {
            throw new ResourceNotFoundException("Medição não encontrada para o indicador informado");
        }
    }

    private MedicaoIndicadorDTO toDTO(MedicaoIndicador medicao) {
        return new MedicaoIndicadorDTO(medicao.getId(), medicao.getIndicador().getId(), medicao.getValor(),
                medicao.getDataMedicao(), medicao.getObservacao());
    }
}
