CREATE TABLE tb_risco_parceria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parceria_id UUID NOT NULL,
    descricao TEXT NOT NULL,
    responsavel VARCHAR(150) NOT NULL,
    probabilidade SMALLINT NOT NULL,
    impacto SMALLINT NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_risco_parceria
        FOREIGN KEY (parceria_id) REFERENCES tb_parceria(id) ON DELETE CASCADE,
    CONSTRAINT ck_risco_probabilidade CHECK (probabilidade BETWEEN 1 AND 5),
    CONSTRAINT ck_risco_impacto CHECK (impacto BETWEEN 1 AND 5)
);

CREATE INDEX idx_risco_parceria ON tb_risco_parceria(parceria_id);

CREATE TABLE tb_acao_mitigacao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    risco_id UUID NOT NULL,
    descricao TEXT NOT NULL,
    responsavel VARCHAR(150) NOT NULL,
    prazo DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_acao_mitigacao_risco
        FOREIGN KEY (risco_id) REFERENCES tb_risco_parceria(id) ON DELETE CASCADE,
    CONSTRAINT ck_acao_mitigacao_status
        CHECK (status IN ('PENDENTE', 'EM_ANDAMENTO', 'CONCLUIDA', 'CANCELADA'))
);

CREATE INDEX idx_acao_mitigacao_risco ON tb_acao_mitigacao(risco_id);

CREATE TABLE tb_orcamento_parceria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parceria_id UUID NOT NULL UNIQUE,
    valor_orcado NUMERIC(14, 2) NOT NULL DEFAULT 0,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orcamento_parceria
        FOREIGN KEY (parceria_id) REFERENCES tb_parceria(id) ON DELETE CASCADE,
    CONSTRAINT ck_orcamento_valor CHECK (valor_orcado >= 0)
);

CREATE TABLE tb_lancamento_financeiro_parceria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parceria_id UUID NOT NULL,
    descricao VARCHAR(300) NOT NULL,
    valor NUMERIC(14, 2) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    data_lancamento DATE NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lancamento_financeiro_parceria
        FOREIGN KEY (parceria_id) REFERENCES tb_parceria(id) ON DELETE CASCADE,
    CONSTRAINT ck_lancamento_valor CHECK (valor > 0),
    CONSTRAINT ck_lancamento_tipo CHECK (tipo IN ('RECEITA', 'DESPESA'))
);

CREATE INDEX idx_lancamento_financeiro_parceria
    ON tb_lancamento_financeiro_parceria(parceria_id, data_lancamento DESC);
