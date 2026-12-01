package br.com.bbts.gpe.gpe_backend.controller;

import br.com.bbts.gpe.gpe_backend.dto.EvidenciaEntregaDTO;
import br.com.bbts.gpe.gpe_backend.service.EvidenciaEntregaService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
public class EvidenciaEntregaController {
    private final EvidenciaEntregaService evidenciaService;

    public EvidenciaEntregaController(EvidenciaEntregaService evidenciaService) {
        this.evidenciaService = evidenciaService;
    }

    @GetMapping("/api/v1/entregas/{entregaId}/evidencias")
    public ResponseEntity<List<EvidenciaEntregaDTO>> listar(@PathVariable UUID entregaId) {
        return ResponseEntity.ok(evidenciaService.listar(entregaId));
    }

    @PostMapping(value = "/api/v1/entregas/{entregaId}/evidencias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS', 'ANALISTA')")
    public ResponseEntity<EvidenciaEntregaDTO> criar(@PathVariable UUID entregaId,
                                                      @RequestPart("arquivo") MultipartFile arquivo) {
        return ResponseEntity.status(201).body(evidenciaService.criar(entregaId, arquivo));
    }

    @GetMapping("/api/v1/evidencias/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        EvidenciaEntregaService.Download arquivo = evidenciaService.buscarArquivo(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(arquivo.nomeOriginal(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(arquivo.tipoConteudo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(arquivo.resource());
    }

    @DeleteMapping("/api/v1/evidencias/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR_PARCEIRAS')")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        evidenciaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
