package br.com.bbts.gpe.gpe_backend.domain.model;

public enum CriticidadeRisco {
    BAIXA,
    MODERADA,
    ALTA,
    CRITICA;

    public static CriticidadeRisco dePontuacao(int pontuacao) {
        if (pontuacao <= 4) return BAIXA;
        if (pontuacao <= 9) return MODERADA;
        if (pontuacao <= 16) return ALTA;
        return CRITICA;
    }
}
