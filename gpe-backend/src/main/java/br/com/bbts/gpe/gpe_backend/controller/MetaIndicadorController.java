package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.MetaIndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.MetaIndicadorRequestDTO;
import br.com.bbts.gpe.gpe_backend.service.MetaIndicadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/indicadores/{indicadorId}/metas")
public class MetaIndicadorController {
    private final MetaIndicadorService metaService;

    public MetaIndicadorController(MetaIndicadorService metaService) {
        this.metaService = metaService;
    }

    @GetMapping
    public ResponseEntity<List<MetaIndicadorDTO>> listar(@PathVariable UUID indicadorId) {
        return ResponseEntity.ok(metaService.listar(indicadorId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<MetaIndicadorDTO> criar(@PathVariable UUID indicadorId,
                                                  @Valid @RequestBody MetaIndicadorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(metaService.criar(indicadorId, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<MetaIndicadorDTO> atualizar(@PathVariable UUID indicadorId, @PathVariable UUID id,
                                                      @Valid @RequestBody MetaIndicadorRequestDTO request) {
        return ResponseEntity.ok(metaService.atualizar(indicadorId, id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluir(@PathVariable UUID indicadorId, @PathVariable UUID id) {
        metaService.excluir(indicadorId, id);
        return ResponseEntity.noContent().build();
    }
}
