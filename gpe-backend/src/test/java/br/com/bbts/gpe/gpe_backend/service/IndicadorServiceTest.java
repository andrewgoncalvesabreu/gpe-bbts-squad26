package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.Indicador;
import br.com.bbts.gpe.gpe_backend.domain.model.MedicaoIndicador;
import br.com.bbts.gpe.gpe_backend.domain.repository.IndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.MedicaoIndicadorRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ParceriaRepository;
import br.com.bbts.gpe.gpe_backend.domain.repository.ProjetoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IndicadorServiceTest {
    @Mock private IndicadorRepository indicadorRepository;
    @Mock private ParceriaRepository parceriaRepository;
    @Mock private ProjetoRepository projetoRepository;
    @Mock private MedicaoIndicadorRepository medicaoRepository;
    @Mock private AuditoriaService auditoriaService;
    @InjectMocks private IndicadorService indicadorService;

    @Test
    void recalculatesSumAverageAndCountFromMeasurements() {
        UUID id = UUID.randomUUID();
        when(medicaoRepository.findByIndicadorIdOrderByDataMedicaoDesc(id)).thenReturn(List.of(
                medicao("10.0000"), medicao("20.0000")));

        Indicador indicador = Indicador.builder().id(id).operacaoApuracao("SOMA").build();
        indicadorService.recalcular(indicador);
        assertEquals(new BigDecimal("30.0000"), indicador.getValorApurado());

        indicador.setOperacaoApuracao("MEDIA");
        indicadorService.recalcular(indicador);
        assertEquals(new BigDecimal("15.0000"), indicador.getValorApurado());

        indicador.setOperacaoApuracao("CONTAGEM");
        indicadorService.recalcular(indicador);
        assertEquals(new BigDecimal("2"), indicador.getValorApurado());
    }

    @Test
    void clearsCalculatedValueWhenThereAreNoMeasurements() {
        UUID id = UUID.randomUUID();
        when(medicaoRepository.findByIndicadorIdOrderByDataMedicaoDesc(id)).thenReturn(List.of());
        Indicador indicador = Indicador.builder().id(id).operacaoApuracao("SOMA")
                .valorApurado(BigDecimal.TEN).build();

        indicadorService.recalcular(indicador);

        assertNull(indicador.getValorApurado());
    }

    private MedicaoIndicador medicao(String value) {
        return MedicaoIndicador.builder().valor(new BigDecimal(value)).build();
    }
}
