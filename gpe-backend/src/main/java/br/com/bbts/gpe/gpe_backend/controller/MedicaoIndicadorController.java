package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.MedicaoIndicadorDTO;
import br.com.bbts.gpe.gpe_backend.dto.MedicaoIndicadorRequestDTO;
import br.com.bbts.gpe.gpe_backend.service.MedicaoIndicadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/indicadores/{indicadorId}/medicoes")
public class MedicaoIndicadorController {
    private final MedicaoIndicadorService medicaoService;

    public MedicaoIndicadorController(MedicaoIndicadorService medicaoService) {
        this.medicaoService = medicaoService;
    }

    @GetMapping
    public ResponseEntity<List<MedicaoIndicadorDTO>> listar(@PathVariable UUID indicadorId) {
        return ResponseEntity.ok(medicaoService.listar(indicadorId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<MedicaoIndicadorDTO> criar(@PathVariable UUID indicadorId,
                                                     @Valid @RequestBody MedicaoIndicadorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicaoService.criar(indicadorId, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<MedicaoIndicadorDTO> atualizar(@PathVariable UUID indicadorId, @PathVariable UUID id,
                                                         @Valid @RequestBody MedicaoIndicadorRequestDTO request) {
        return ResponseEntity.ok(medicaoService.atualizar(indicadorId, id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluir(@PathVariable UUID indicadorId, @PathVariable UUID id) {
        medicaoService.excluir(indicadorId, id);
        return ResponseEntity.noContent().build();
    }
}
