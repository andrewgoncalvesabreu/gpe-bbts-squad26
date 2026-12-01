package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.IndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.IndicadorRequestDTO;
import br.com.bbts.gpe.gpe_backend.service.IndicadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/indicadores")
public class IndicadorController {
    private final IndicadorService indicadorService;

    public IndicadorController(IndicadorService indicadorService) {
        this.indicadorService = indicadorService;
    }

    @GetMapping
    public ResponseEntity<List<IndicadorDTO>> listar(@RequestParam(required = false) UUID parceriaId,
                                                     @RequestParam(required = false) UUID projetoId) {
        return ResponseEntity.ok(indicadorService.listar(parceriaId, projetoId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<IndicadorDTO> criar(@Valid @RequestBody IndicadorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(indicadorService.criar(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<IndicadorDTO> atualizar(@PathVariable UUID id,
                                                  @Valid @RequestBody IndicadorRequestDTO request) {
        return ResponseEntity.ok(indicadorService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        indicadorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
