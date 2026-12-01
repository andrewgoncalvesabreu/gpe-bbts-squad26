package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.AtividadeProjetoDTO;
import br.com.bbts.gpe.gpe_backend.dto.AtividadeProjetoRequestDTO;
import br.com.bbts.gpe.gpe_backend.service.AtividadeProjetoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projetos/{projetoId}/atividades")
public class AtividadeProjetoController {
    private final AtividadeProjetoService atividadeService;

    public AtividadeProjetoController(AtividadeProjetoService atividadeService) {
        this.atividadeService = atividadeService;
    }

    @GetMapping
    public ResponseEntity<List<AtividadeProjetoDTO>> listar(@PathVariable UUID projetoId) {
        return ResponseEntity.ok(atividadeService.listar(projetoId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<AtividadeProjetoDTO> criar(@PathVariable UUID projetoId,
                                                     @Valid @RequestBody AtividadeProjetoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atividadeService.criar(projetoId, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<AtividadeProjetoDTO> atualizar(@PathVariable UUID projetoId, @PathVariable UUID id,
                                                         @Valid @RequestBody AtividadeProjetoRequestDTO request) {
        return ResponseEntity.ok(atividadeService.atualizar(projetoId, id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluir(@PathVariable UUID projetoId, @PathVariable UUID id) {
        atividadeService.excluir(projetoId, id);
        return ResponseEntity.noContent().build();
    }
}
