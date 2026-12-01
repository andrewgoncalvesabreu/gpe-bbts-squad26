package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.*;
import br.com.bbts.gpe.gpe_backend.service.GestaoParceriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/parcerias/{parceriaId}")
public class GestaoParceriaController {
    private final GestaoParceriaService service;

    public GestaoParceriaController(GestaoParceriaService service) {
        this.service = service;
    }

    @GetMapping("/riscos")
    public ResponseEntity<List<RiscoParceriaDTO>> listarRiscos(@PathVariable UUID parceriaId) {
        return ResponseEntity.ok(service.listarRiscos(parceriaId));
    }

    @PostMapping("/riscos")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<RiscoParceriaDTO> criarRisco(
            @PathVariable UUID parceriaId, @Valid @RequestBody RiscoParceriaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarRisco(parceriaId, request));
    }

    @PutMapping("/riscos/{riscoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<RiscoParceriaDTO> atualizarRisco(
            @PathVariable UUID parceriaId, @PathVariable UUID riscoId,
            @Valid @RequestBody RiscoParceriaRequestDTO request) {
        return ResponseEntity.ok(service.atualizarRisco(parceriaId, riscoId, request));
    }

    @DeleteMapping("/riscos/{riscoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluirRisco(@PathVariable UUID parceriaId, @PathVariable UUID riscoId) {
        service.excluirRisco(parceriaId, riscoId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/riscos/{riscoId}/acoes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<AcaoMitigacaoDTO> criarAcao(
            @PathVariable UUID parceriaId, @PathVariable UUID riscoId,
            @Valid @RequestBody AcaoMitigacaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarAcao(parceriaId, riscoId, request));
    }

    @PutMapping("/riscos/{riscoId}/acoes/{acaoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<AcaoMitigacaoDTO> atualizarAcao(
            @PathVariable UUID parceriaId, @PathVariable UUID riscoId, @PathVariable UUID acaoId,
            @Valid @RequestBody AcaoMitigacaoRequestDTO request) {
        return ResponseEntity.ok(service.atualizarAcao(parceriaId, riscoId, acaoId, request));
    }

    @DeleteMapping("/riscos/{riscoId}/acoes/{acaoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluirAcao(
            @PathVariable UUID parceriaId, @PathVariable UUID riscoId, @PathVariable UUID acaoId) {
        service.excluirAcao(parceriaId, riscoId, acaoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/lancamentos")
    public ResponseEntity<List<LancamentoFinanceiroDTO>> listarLancamentos(@PathVariable UUID parceriaId) {
        return ResponseEntity.ok(service.listarLancamentos(parceriaId));
    }

    @PostMapping("/lancamentos")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<LancamentoFinanceiroDTO> criarLancamento(
            @PathVariable UUID parceriaId, @Valid @RequestBody LancamentoFinanceiroRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarLancamento(parceriaId, request));
    }

    @PutMapping("/lancamentos/{lancamentoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<LancamentoFinanceiroDTO> atualizarLancamento(
            @PathVariable UUID parceriaId, @PathVariable UUID lancamentoId,
            @Valid @RequestBody LancamentoFinanceiroRequestDTO request) {
        return ResponseEntity.ok(service.atualizarLancamento(parceriaId, lancamentoId, request));
    }

    @DeleteMapping("/lancamentos/{lancamentoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluirLancamento(
            @PathVariable UUID parceriaId, @PathVariable UUID lancamentoId) {
        service.excluirLancamento(parceriaId, lancamentoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orcamento")
    public ResponseEntity<OrcamentoParceriaDTO> obterOrcamento(@PathVariable UUID parceriaId) {
        return ResponseEntity.ok(service.obterOrcamento(parceriaId));
    }

    @PutMapping("/orcamento")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<OrcamentoParceriaDTO> salvarOrcamento(
            @PathVariable UUID parceriaId, @Valid @RequestBody OrcamentoParceriaRequestDTO request) {
        return ResponseEntity.ok(service.salvarOrcamento(parceriaId, request));
    }

    @GetMapping("/prestacao-contas")
    public ResponseEntity<PrestacaoContasDTO> obterPrestacaoContas(@PathVariable UUID parceriaId) {
        return ResponseEntity.ok(service.obterPrestacaoContas(parceriaId));
    }
}
