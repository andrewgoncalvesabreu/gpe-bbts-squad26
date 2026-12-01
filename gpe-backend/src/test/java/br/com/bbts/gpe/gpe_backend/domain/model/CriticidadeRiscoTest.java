package br.com.bbts.gpe.gpe_backend.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CriticidadeRiscoTest {
    @Test
    void mapsRiskScoreToDocumentedMatrixBands() {
        assertEquals(CriticidadeRisco.BAIXA, CriticidadeRisco.dePontuacao(1));
        assertEquals(CriticidadeRisco.BAIXA, CriticidadeRisco.dePontuacao(4));
        assertEquals(CriticidadeRisco.MODERADA, CriticidadeRisco.dePontuacao(5));
        assertEquals(CriticidadeRisco.MODERADA, CriticidadeRisco.dePontuacao(9));
        assertEquals(CriticidadeRisco.ALTA, CriticidadeRisco.dePontuacao(10));
        assertEquals(CriticidadeRisco.ALTA, CriticidadeRisco.dePontuacao(16));
        assertEquals(CriticidadeRisco.CRITICA, CriticidadeRisco.dePontuacao(17));
        assertEquals(CriticidadeRisco.CRITICA, CriticidadeRisco.dePontuacao(25));
    }
}
