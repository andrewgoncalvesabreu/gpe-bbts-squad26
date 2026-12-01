package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.*;
import br.com.bbts.gpe.gpe_backend.service.ComiteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/comites")
public class ComiteController {
    private final ComiteService comiteService;

    public ComiteController(ComiteService comiteService) {
        this.comiteService = comiteService;
    }

    @GetMapping
    public ResponseEntity<List<ComiteDTO>> listar(@RequestParam(required = false) UUID parceriaId) {
        return ResponseEntity.ok(comiteService.listar(parceriaId));
    }

    @GetMapping("/{comiteId}")
    public ResponseEntity<ComiteDTO> buscar(@PathVariable UUID comiteId) {
        return ResponseEntity.ok(comiteService.buscar(comiteId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComiteDTO> criar(@Valid @RequestBody ComiteRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comiteService.criar(request));
    }

    @PutMapping("/{comiteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComiteDTO> atualizar(
            @PathVariable UUID comiteId, @Valid @RequestBody ComiteRequestDTO request) {
        return ResponseEntity.ok(comiteService.atualizar(comiteId, request));
    }

    @DeleteMapping("/{comiteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluir(@PathVariable UUID comiteId) {
        comiteService.excluir(comiteId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{comiteId}/participantes")
    public ResponseEntity<List<ComiteParticipanteDTO>> listarParticipantes(@PathVariable UUID comiteId) {
        return ResponseEntity.ok(comiteService.listarParticipantes(comiteId));
    }

    @PostMapping("/{comiteId}/participantes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComiteParticipanteDTO> criarParticipante(
            @PathVariable UUID comiteId, @Valid @RequestBody ComiteParticipanteRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(comiteService.criarParticipante(comiteId, request));
    }

    @PutMapping("/{comiteId}/participantes/{participanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComiteParticipanteDTO> atualizarParticipante(
            @PathVariable UUID comiteId,
            @PathVariable UUID participanteId,
            @Valid @RequestBody ComiteParticipanteRequestDTO request) {
        return ResponseEntity.ok(comiteService.atualizarParticipante(comiteId, participanteId, request));
    }

    @DeleteMapping("/{comiteId}/participantes/{participanteId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluirParticipante(
            @PathVariable UUID comiteId, @PathVariable UUID participanteId) {
        comiteService.excluirParticipante(comiteId, participanteId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{comiteId}/reunioes")
    public ResponseEntity<List<ComiteReuniaoDTO>> listarReunioes(@PathVariable UUID comiteId) {
        return ResponseEntity.ok(comiteService.listarReunioes(comiteId));
    }

    @GetMapping("/{comiteId}/reunioes/{reuniaoId}")
    public ResponseEntity<ComiteReuniaoDTO> buscarReuniao(
            @PathVariable UUID comiteId, @PathVariable UUID reuniaoId) {
        return ResponseEntity.ok(comiteService.buscarReuniao(comiteId, reuniaoId));
    }

    @PostMapping("/{comiteId}/reunioes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComiteReuniaoDTO> criarReuniao(
            @PathVariable UUID comiteId, @Valid @RequestBody ComiteReuniaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comiteService.criarReuniao(comiteId, request));
    }

    @PutMapping("/{comiteId}/reunioes/{reuniaoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComiteReuniaoDTO> atualizarReuniao(
            @PathVariable UUID comiteId,
            @PathVariable UUID reuniaoId,
            @Valid @RequestBody ComiteReuniaoRequestDTO request) {
        return ResponseEntity.ok(comiteService.atualizarReuniao(comiteId, reuniaoId, request));
    }

    @DeleteMapping("/{comiteId}/reunioes/{reuniaoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluirReuniao(
            @PathVariable UUID comiteId, @PathVariable UUID reuniaoId) {
        comiteService.excluirReuniao(comiteId, reuniaoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pendencias")
    public ResponseEntity<List<ComitePendenciaDTO>> listarPendencias(
            @RequestParam(required = false) UUID comiteId,
            @RequestParam(required = false) UUID reuniaoId) {
        return ResponseEntity.ok(comiteService.listarPendencias(comiteId, reuniaoId));
    }

    @PostMapping("/{comiteId}/reunioes/{reuniaoId}/pendencias")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComitePendenciaDTO> criarPendencia(
            @PathVariable UUID comiteId,
            @PathVariable UUID reuniaoId,
            @Valid @RequestBody ComitePendenciaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(comiteService.criarPendencia(comiteId, reuniaoId, request));
    }

    @PutMapping("/pendencias/{pendenciaId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComitePendenciaDTO> atualizarPendencia(
            @PathVariable UUID pendenciaId, @Valid @RequestBody ComitePendenciaRequestDTO request) {
        return ResponseEntity.ok(comiteService.atualizarPendencia(pendenciaId, request));
    }

    @PatchMapping("/pendencias/{pendenciaId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<ComitePendenciaDTO> atualizarStatusPendencia(
            @PathVariable UUID pendenciaId, @Valid @RequestBody ComitePendenciaStatusDTO request) {
        return ResponseEntity.ok(comiteService.atualizarStatusPendencia(pendenciaId, request));
    }

    @DeleteMapping("/pendencias/{pendenciaId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluirPendencia(@PathVariable UUID pendenciaId) {
        comiteService.excluirPendencia(pendenciaId);
        return ResponseEntity.noContent().build();
    }
}
