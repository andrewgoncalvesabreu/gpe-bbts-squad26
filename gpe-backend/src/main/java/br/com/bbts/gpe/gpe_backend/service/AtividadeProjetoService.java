package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.AtividadeProjeto;
import br.com.bbts.gpe.gpe_backend.domain.model.Projeto;
import br.com.bbts.gpe.gpe_backend.domain.repository.AtividadeProjetoRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ProjetoRepository;
import br.com.bbts.gpe.gpe_backend.dto.AtividadeProjetoDTO;
import br.com.bbts.gpe.gpe_backend.dto.AtividadeProjetoRequestDTO;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AtividadeProjetoService {
    private final AtividadeProjetoRepository atividadeRepository;
    private final ProjetoRepository projetoRepository;
    private final AuditoriaService auditoriaService;

    public AtividadeProjetoService(AtividadeProjetoRepository atividadeRepository, ProjetoRepository projetoRepository, AuditoriaService auditoriaService) {
        this.atividadeRepository = atividadeRepository;
        this.projetoRepository = projetoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<AtividadeProjetoDTO> listar(UUID projetoId) {
        buscarProjeto(projetoId);
        return atividadeRepository.findByProjetoIdOrderByDataCriacaoDesc(projetoId).stream().map(this::toDTO).toList();
    }

    @Transactional
    public AtividadeProjetoDTO criar(UUID projetoId, AtividadeProjetoRequestDTO request) {
        validarDatas(request);
        AtividadeProjeto salvo = atividadeRepository.save(AtividadeProjeto.builder()
                .projeto(buscarProjeto(projetoId))
                .titulo(request.titulo().trim())
                .descricao(limpar(request.descricao()))
                .responsavel(limpar(request.responsavel()))
                .dataInicio(request.dataInicio())
                .dataFim(request.dataFim())
                .status(request.status().trim().toUpperCase())
                .build());
        auditoriaService.registrar("CREATE", "AtividadeProjeto", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public AtividadeProjetoDTO atualizar(UUID projetoId, UUID id, AtividadeProjetoRequestDTO request) {
        validarDatas(request);
        buscarProjeto(projetoId);
        AtividadeProjeto atividade = atividadeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atividade não encontrada: " + id));
        if (!atividade.getProjeto().getId().equals(projetoId)) {
            throw new ResourceNotFoundException("Atividade não encontrada para o projeto informado");
        }
        atividade.setTitulo(request.titulo().trim());
        atividade.setDescricao(limpar(request.descricao()));
        atividade.setResponsavel(limpar(request.responsavel()));
        atividade.setDataInicio(request.dataInicio());
        atividade.setDataFim(request.dataFim());
        atividade.setStatus(request.status().trim().toUpperCase());
        AtividadeProjeto salvo = atividadeRepository.save(atividade);
        auditoriaService.registrar("UPDATE", "AtividadeProjeto", salvo.getId(), null, salvo, null);
        return toDTO(salvo);
    }

    @Transactional
    public void excluir(UUID projetoId, UUID id) {
        buscarProjeto(projetoId);
        AtividadeProjeto atividade = atividadeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atividade não encontrada: " + id));
        if (!atividade.getProjeto().getId().equals(projetoId)) {
            throw new ResourceNotFoundException("Atividade não encontrada para o projeto informado");
        }
        atividadeRepository.delete(atividade);
        auditoriaService.registrar("DELETE", "AtividadeProjeto", id, atividade, null, null);
    }

    private void validarDatas(AtividadeProjetoRequestDTO request) {
        if (request.dataInicio() != null && request.dataFim() != null
                && request.dataFim().isBefore(request.dataInicio())) {
            throw new BusinessException("A data final da atividade não pode ser anterior à data inicial");
        }
    }

    private Projeto buscarProjeto(UUID id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado: " + id));
    }

    private String limpar(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private AtividadeProjetoDTO toDTO(AtividadeProjeto atividade) {
        return new AtividadeProjetoDTO(atividade.getId(), atividade.getProjeto().getId(), atividade.getTitulo(),
                atividade.getDescricao(), atividade.getResponsavel(), atividade.getDataInicio(), atividade.getDataFim(),
                atividade.getStatus(), atividade.getDataCriacao());
    }
}
