package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.*;
import br.com.bbts.gpe.gpe_backend.domain.repository.*;
import br.com.bbts.gpe.gpe_backend.dto.*;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ComiteService {
    private static final List<String> STATUS_PENDENCIA = List.of("ABERTA", "EM_ANDAMENTO", "CONCLUIDA");

    private final ComiteRepository comiteRepository;
    private final ComiteParticipanteRepository participanteRepository;
    private final ComiteReuniaoRepository reuniaoRepository;
    private final ComitePendenciaRepository pendenciaRepository;
    private final ParceriaRepository parceriaRepository;
    private final AuditoriaService auditoriaService;

    public ComiteService(
            ComiteRepository comiteRepository,
            ComiteParticipanteRepository participanteRepository,
            ComiteReuniaoRepository reuniaoRepository,
            ComitePendenciaRepository pendenciaRepository,
            ParceriaRepository parceriaRepository,
            AuditoriaService auditoriaService) {
        this.comiteRepository = comiteRepository;
        this.participanteRepository = participanteRepository;
        this.reuniaoRepository = reuniaoRepository;
        this.pendenciaRepository = pendenciaRepository;
        this.parceriaRepository = parceriaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<ComiteDTO> listar(UUID parceriaId) {
        if (parceriaId != null) {
            buscarParceria(parceriaId);
            return comiteRepository.findByParceriaIdOrderByNomeAsc(parceriaId)
                    .stream().map(this::toDTO).toList();
        }
        return comiteRepository.findAllByOrderByNomeAsc().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ComiteDTO buscar(UUID id) {
        return toDTO(buscarComite(id));
    }

    @Transactional
    public ComiteDTO criar(ComiteRequestDTO request) {
        Comite comite = Comite.builder()
                .parceria(buscarParceria(request.parceriaId()))
                .nome(request.nome().trim())
                .descricao(request.descricao().trim())
                .status("ATIVO")
                .build();
        Comite salvo = comiteRepository.save(comite);
        auditoriaService.registrar("CREATE", "Comite", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public ComiteDTO atualizar(UUID id, ComiteRequestDTO request) {
        Comite comite = buscarComite(id);
        comite.setParceria(buscarParceria(request.parceriaId()));
        comite.setNome(request.nome().trim());
        comite.setDescricao(request.descricao().trim());
        Comite salvo = comiteRepository.save(comite);
        auditoriaService.registrar("UPDATE", "Comite", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluir(UUID id) {
        Comite comite = buscarComite(id);
        if (participanteRepository.existsByComiteId(id) || reuniaoRepository.existsByComiteId(id)) {
            throw new BusinessException("Não é possível excluir um comitê com participantes ou reuniões cadastrados");
        }
        comiteRepository.delete(comite);
        auditoriaService.registrar("DELETE", "Comite", id, comite, null, null);
    }

    @Transactional(readOnly = true)
    public List<ComiteParticipanteDTO> listarParticipantes(UUID comiteId) {
        buscarComite(comiteId);
        return participanteRepository.findByComiteIdOrderByNomeAsc(comiteId)
                .stream().map(this::toDTO).toList();
    }

    @Transactional
    public ComiteParticipanteDTO criarParticipante(UUID comiteId, ComiteParticipanteRequestDTO request) {
        ComiteParticipante participante = ComiteParticipante.builder()
                .comite(buscarComite(comiteId))
                .nome(request.nome().trim())
                .cargo(request.cargo().trim())
                .email(normalizarOpcional(request.email()))
                .build();
        ComiteParticipante salvo = participanteRepository.save(participante);
        auditoriaService.registrar("CREATE", "ComiteParticipante", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public ComiteParticipanteDTO atualizarParticipante(
            UUID comiteId, UUID participanteId, ComiteParticipanteRequestDTO request) {
        ComiteParticipante participante = buscarParticipante(comiteId, participanteId);
        participante.setNome(request.nome().trim());
        participante.setCargo(request.cargo().trim());
        participante.setEmail(normalizarOpcional(request.email()));
        ComiteParticipante salvo = participanteRepository.save(participante);
        auditoriaService.registrar("UPDATE", "ComiteParticipante", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluirParticipante(UUID comiteId, UUID participanteId) {
        ComiteParticipante participante = buscarParticipante(comiteId, participanteId);
        if (reuniaoRepository.existsByParticipantesId(participanteId)) {
            throw new BusinessException("Não é possível excluir um participante vinculado a reuniões");
        }
        participanteRepository.delete(participante);
        auditoriaService.registrar("DELETE", "ComiteParticipante", participanteId, participante, null, null);
    }

    @Transactional(readOnly = true)
    public List<ComiteReuniaoDTO> listarReunioes(UUID comiteId) {
        buscarComite(comiteId);
        return reuniaoRepository.findByComiteIdOrderByDataReuniaoDesc(comiteId)
                .stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ComiteReuniaoDTO buscarReuniao(UUID comiteId, UUID reuniaoId) {
        return toDTO(buscarReuniaoDoComite(comiteId, reuniaoId));
    }

    @Transactional
    public ComiteReuniaoDTO criarReuniao(UUID comiteId, ComiteReuniaoRequestDTO request) {
        Comite comite = buscarComite(comiteId);
        ComiteReuniao reuniao = ComiteReuniao.builder()
                .comite(comite)
                .dataReuniao(request.dataReuniao())
                .participantes(buscarParticipantesDaReuniao(comiteId, request.participantesIds()))
                .pauta(request.pauta().trim())
                .ata(request.ata().trim())
                .deliberacoes(request.deliberacoes().trim())
                .build();
        ComiteReuniao salvo = reuniaoRepository.save(reuniao);
        auditoriaService.registrar("CREATE", "ComiteReuniao", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public ComiteReuniaoDTO atualizarReuniao(
            UUID comiteId, UUID reuniaoId, ComiteReuniaoRequestDTO request) {
        ComiteReuniao reuniao = buscarReuniaoDoComite(comiteId, reuniaoId);
        reuniao.setDataReuniao(request.dataReuniao());
        reuniao.setParticipantes(buscarParticipantesDaReuniao(comiteId, request.participantesIds()));
        reuniao.setPauta(request.pauta().trim());
        reuniao.setAta(request.ata().trim());
        reuniao.setDeliberacoes(request.deliberacoes().trim());
        ComiteReuniao salvo = reuniaoRepository.save(reuniao);
        auditoriaService.registrar("UPDATE", "ComiteReuniao", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluirReuniao(UUID comiteId, UUID reuniaoId) {
        ComiteReuniao reuniao = buscarReuniaoDoComite(comiteId, reuniaoId);
        if (pendenciaRepository.existsByReuniaoId(reuniaoId)) {
            throw new BusinessException("Não é possível excluir uma reunião com pendências cadastradas");
        }
        reuniaoRepository.delete(reuniao);
        auditoriaService.registrar("DELETE", "ComiteReuniao", reuniaoId, reuniao, null, null);
    }

    @Transactional(readOnly = true)
    public List<ComitePendenciaDTO> listarPendencias(UUID comiteId, UUID reuniaoId) {
        if (reuniaoId != null) {
            ComiteReuniao reuniao = buscarReuniao(reuniaoId);
            if (comiteId != null && !reuniao.getComite().getId().equals(comiteId)) {
                throw new BusinessException("A reunião informada não pertence ao comitê selecionado");
            }
            return pendenciaRepository.findByReuniaoIdOrderByPrazoAsc(reuniaoId)
                    .stream().map(this::toDTO).toList();
        }
        if (comiteId != null) {
            buscarComite(comiteId);
            return pendenciaRepository.findByReuniaoComiteIdOrderByPrazoAsc(comiteId)
                    .stream().map(this::toDTO).toList();
        }
        return pendenciaRepository.findAllByOrderByPrazoAsc().stream().map(this::toDTO).toList();
    }

    @Transactional
    public ComitePendenciaDTO criarPendencia(UUID comiteId, UUID reuniaoId, ComitePendenciaRequestDTO request) {
        ComiteReuniao reuniao = buscarReuniaoDoComite(comiteId, reuniaoId);
        validarStatus(request.status());
        ComitePendencia pendencia = ComitePendencia.builder()
                .reuniao(reuniao)
                .descricao(request.descricao().trim())
                .responsavel(request.responsavel().trim())
                .prazo(request.prazo())
                .status(request.status())
                .build();
        ComitePendencia salvo = pendenciaRepository.save(pendencia);
        auditoriaService.registrar("CREATE", "ComitePendencia", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public ComitePendenciaDTO atualizarPendencia(UUID id, ComitePendenciaRequestDTO request) {
        ComitePendencia pendencia = buscarPendencia(id);
        validarStatus(request.status());
        pendencia.setDescricao(request.descricao().trim());
        pendencia.setResponsavel(request.responsavel().trim());
        pendencia.setPrazo(request.prazo());
        pendencia.setStatus(request.status());
        ComitePendencia salvo = pendenciaRepository.save(pendencia);
        auditoriaService.registrar("UPDATE", "ComitePendencia", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public ComitePendenciaDTO atualizarStatusPendencia(UUID id, ComitePendenciaStatusDTO request) {
        ComitePendencia pendencia = buscarPendencia(id);
        validarStatus(request.status());
        pendencia.setStatus(request.status());
        ComitePendencia salvo = pendenciaRepository.save(pendencia);
        auditoriaService.registrar("UPDATE_STATUS", "ComitePendencia", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluirPendencia(UUID id) {
        ComitePendencia pendencia = buscarPendencia(id);
        pendenciaRepository.delete(pendencia);
        auditoriaService.registrar("DELETE", "ComitePendencia", id, pendencia, null, null);
    }

    private Comite buscarComite(UUID id) {
        return comiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comitê não encontrado: " + id));
    }

    private Parceria buscarParceria(UUID id) {
        return parceriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parceria não encontrada: " + id));
    }

    private ComiteParticipante buscarParticipante(UUID comiteId, UUID participanteId) {
        buscarComite(comiteId);
        return participanteRepository.findByIdAndComiteId(participanteId, comiteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Participante não encontrado no comitê informado: " + participanteId));
    }

    private ComiteReuniao buscarReuniao(UUID id) {
        return reuniaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reunião não encontrada: " + id));
    }

    private ComiteReuniao buscarReuniaoDoComite(UUID comiteId, UUID reuniaoId) {
        buscarComite(comiteId);
        return reuniaoRepository.findByIdAndComiteId(reuniaoId, comiteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reunião não encontrada no comitê informado: " + reuniaoId));
    }

    private ComitePendencia buscarPendencia(UUID id) {
        return pendenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pendência não encontrada: " + id));
    }

    private List<ComiteParticipante> buscarParticipantesDaReuniao(UUID comiteId, List<UUID> participantesIds) {
        if (participantesIds.stream().distinct().count() != participantesIds.size()) {
            throw new BusinessException("A lista de participantes da reunião não pode conter duplicados");
        }
        List<ComiteParticipante> participantes = participanteRepository.findAllById(participantesIds);
        if (participantes.size() != participantesIds.size()
                || participantes.stream().anyMatch(p -> !p.getComite().getId().equals(comiteId))) {
            throw new BusinessException("Todos os participantes da reunião devem pertencer ao comitê informado");
        }
        return participantes;
    }

    private void validarStatus(String status) {
        if (!STATUS_PENDENCIA.contains(status)) {
            throw new BusinessException("Status inválido. Use ABERTA, EM_ANDAMENTO ou CONCLUIDA");
        }
    }

    private String normalizarOpcional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ComiteDTO toDTO(Comite comite) {
        return new ComiteDTO(comite.getId(), comite.getParceria().getId(),
                comite.getParceria().getNome(), comite.getNome(), comite.getDescricao(),
                comite.getStatus(), comite.getDataCriacao());
    }

    private ComiteParticipanteDTO toDTO(ComiteParticipante participante) {
        return new ComiteParticipanteDTO(participante.getId(), participante.getComite().getId(),
                participante.getNome(), participante.getCargo(), participante.getEmail());
    }

    private ComiteReuniaoDTO toDTO(ComiteReuniao reuniao) {
        return new ComiteReuniaoDTO(reuniao.getId(), reuniao.getComite().getId(),
                reuniao.getComite().getNome(), reuniao.getDataReuniao(),
                reuniao.getParticipantes().stream().map(this::toDTO).toList(),
                reuniao.getPauta(), reuniao.getAta(), reuniao.getDeliberacoes(), reuniao.getDataCriacao());
    }

    private ComitePendenciaDTO toDTO(ComitePendencia pendencia) {
        return new ComitePendenciaDTO(pendencia.getId(), pendencia.getReuniao().getId(),
                pendencia.getReuniao().getComite().getId(), pendencia.getDescricao(),
                pendencia.getResponsavel(), pendencia.getPrazo(), pendencia.getStatus(),
                pendencia.getDataCriacao());
    }
}
