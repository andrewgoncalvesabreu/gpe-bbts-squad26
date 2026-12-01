CREATE TABLE tb_atividade_projeto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    projeto_id UUID NOT NULL REFERENCES tb_projeto(id) ON DELETE CASCADE,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    responsavel VARCHAR(100),
    data_inicio DATE,
    data_fim DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_atividade_datas CHECK (data_fim IS NULL OR data_inicio IS NULL OR data_fim >= data_inicio)
);
CREATE INDEX idx_atividade_projeto ON tb_atividade_projeto(projeto_id);

CREATE TABLE tb_evidencia_entrega (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entrega_id UUID NOT NULL REFERENCES tb_plano_entrega(id) ON DELETE CASCADE,
    nome_original VARCHAR(255) NOT NULL,
    caminho_armazenado VARCHAR(500) NOT NULL,
    tipo_conteudo VARCHAR(150) NOT NULL,
    tamanho_bytes BIGINT NOT NULL,
    hash_sha256 VARCHAR(64) NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_evidencia_entrega ON tb_evidencia_entrega(entrega_id);

CREATE TABLE tb_indicador (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parceria_id UUID REFERENCES tb_parceria(id),
    projeto_id UUID REFERENCES tb_projeto(id),
    nome VARCHAR(200) NOT NULL,
    descricao TEXT,
    unidade VARCHAR(80) NOT NULL,
    operacao_apuracao VARCHAR(20) NOT NULL DEFAULT 'SOMA',
    valor_apurado NUMERIC(19, 4),
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_indicador_vinculo CHECK ((parceria_id IS NOT NULL AND projeto_id IS NULL) OR
                                           (parceria_id IS NULL AND projeto_id IS NOT NULL)),
    CONSTRAINT ck_indicador_operacao CHECK (operacao_apuracao IN ('SOMA', 'MEDIA', 'MÉDIA', 'CONTAGEM'))
);
CREATE INDEX idx_indicador_parceria ON tb_indicador(parceria_id);
CREATE INDEX idx_indicador_projeto ON tb_indicador(projeto_id);

CREATE TABLE tb_medicao_indicador (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    indicador_id UUID NOT NULL REFERENCES tb_indicador(id) ON DELETE CASCADE,
    valor NUMERIC(19, 4) NOT NULL,
    data_medicao DATE NOT NULL,
    observacao TEXT,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_medicao_indicador ON tb_medicao_indicador(indicador_id);

CREATE TABLE tb_meta_indicador (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    indicador_id UUID NOT NULL REFERENCES tb_indicador(id) ON DELETE CASCADE,
    nome VARCHAR(200) NOT NULL,
    valor_alvo NUMERIC(19, 4) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_meta_datas CHECK (data_fim >= data_inicio)
);
CREATE INDEX idx_meta_indicador ON tb_meta_indicador(indicador_id);
