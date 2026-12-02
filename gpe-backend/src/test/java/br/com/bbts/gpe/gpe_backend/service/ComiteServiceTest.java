package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.*;
import br.com.bbts.gpe.gpe_backend.domain.repository.*;
import br.com.bbts.gpe.gpe_backend.dto.ComiteReuniaoRequestDTO;
import br.com.bbts.gpe.gpe_backend.dto.ComitePendenciaStatusDTO;
import br.com.bbts.gpe.gpe_backend.exception.BusinessException;
import br.com.bbts.gpe.gpe_backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComiteServiceTest {
    @Mock private ComiteRepository comiteRepository;
    @Mock private ComiteParticipanteRepository participanteRepository;
    @Mock private ComiteReuniaoRepository reuniaoRepository;
    @Mock private ComitePendenciaRepository pendenciaRepository;
    @Mock private ParceriaRepository parceriaRepository;
    @Mock private AuditoriaService auditoriaService;
    @InjectMocks private ComiteService comiteService;

    @Test
    void doesNotCreateCommitteeForUnknownPartnership() {
        UUID partnershipId = UUID.randomUUID();
        when(parceriaRepository.findById(partnershipId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> comiteService.criar(
                new br.com.bbts.gpe.gpe_backend.dto.ComiteRequestDTO(partnershipId, "Comitê", "Descrição")));
        verify(comiteRepository, never()).save(any());
    }

    @Test
    void rejectsMeetingParticipantsFromAnotherCommittee() {
        UUID committeeId = UUID.randomUUID();
        UUID participantId = UUID.randomUUID();
        Comite committee = Comite.builder().id(committeeId).build();
        ComiteParticipante foreignParticipant = ComiteParticipante.builder()
                .id(participantId)
                .comite(Comite.builder().id(UUID.randomUUID()).build())
                .build();
        when(comiteRepository.findById(committeeId)).thenReturn(Optional.of(committee));
        when(participanteRepository.findAllById(List.of(participantId))).thenReturn(List.of(foreignParticipant));

        assertThrows(BusinessException.class, () -> comiteService.criarReuniao(committeeId,
                new ComiteReuniaoRequestDTO(LocalDateTime.now(), List.of(participantId), "Pauta", "Ata", "Deliberações")));
        verify(reuniaoRepository, never()).save(any());
    }

    @Test
    void updatesPendenciaStatusAndReturnsUpdatedValue() {
        UUID id = UUID.randomUUID();
        ComiteReuniao reuniao = ComiteReuniao.builder()
                .id(UUID.randomUUID())
                .comite(Comite.builder().id(UUID.randomUUID()).build())
                .build();
        ComitePendencia pendencia = ComitePendencia.builder()
                .id(id)
                .reuniao(reuniao)
                .descricao("Enviar documento")
                .responsavel("Ana")
                .prazo(LocalDate.now().plusDays(5))
                .status("ABERTA")
                .build();
        when(pendenciaRepository.findById(id)).thenReturn(Optional.of(pendencia));
        when(pendenciaRepository.save(pendencia)).thenReturn(pendencia);

        var result = comiteService.atualizarStatusPendencia(id, new ComitePendenciaStatusDTO("CONCLUIDA"));

        assertEquals("CONCLUIDA", result.status());
        verify(pendenciaRepository).save(pendencia);
    }

    @Test
    void preservesCommitteeWhenItHasParticipants() {
        UUID id = UUID.randomUUID();
        when(comiteRepository.findById(id)).thenReturn(Optional.of(Comite.builder().id(id).build()));
        when(participanteRepository.existsByComiteId(id)).thenReturn(true);

        assertThrows(BusinessException.class, () -> comiteService.excluir(id));
        verify(comiteRepository, never()).delete(any(Comite.class));
    }
}
