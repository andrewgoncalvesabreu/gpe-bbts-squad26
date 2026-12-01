CREATE TABLE tb_comite (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parceria_id UUID NOT NULL,
    nome VARCHAR(200) NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ATIVO',
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comite_parceria
        FOREIGN KEY (parceria_id) REFERENCES tb_parceria(id)
);

CREATE INDEX idx_comite_parceria ON tb_comite(parceria_id);

CREATE TABLE tb_comite_participante (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    comite_id UUID NOT NULL,
    nome VARCHAR(200) NOT NULL,
    cargo VARCHAR(150) NOT NULL,
    email VARCHAR(254),
    CONSTRAINT fk_comite_participante_comite
        FOREIGN KEY (comite_id) REFERENCES tb_comite(id)
);

CREATE INDEX idx_comite_participante_comite ON tb_comite_participante(comite_id);

CREATE TABLE tb_comite_reuniao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    comite_id UUID NOT NULL,
    data_reuniao TIMESTAMP NOT NULL,
    pauta TEXT NOT NULL,
    ata TEXT NOT NULL,
    deliberacoes TEXT NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comite_reuniao_comite
        FOREIGN KEY (comite_id) REFERENCES tb_comite(id)
);

CREATE INDEX idx_comite_reuniao_comite_data
    ON tb_comite_reuniao(comite_id, data_reuniao DESC);

CREATE TABLE tb_comite_reuniao_participante (
    reuniao_id UUID NOT NULL,
    participante_id UUID NOT NULL,
    PRIMARY KEY (reuniao_id, participante_id),
    CONSTRAINT fk_reuniao_participante_reuniao
        FOREIGN KEY (reuniao_id) REFERENCES tb_comite_reuniao(id),
    CONSTRAINT fk_reuniao_participante_participante
        FOREIGN KEY (participante_id) REFERENCES tb_comite_participante(id)
);

CREATE TABLE tb_comite_pendencia (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reuniao_id UUID NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    responsavel VARCHAR(200) NOT NULL,
    prazo DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ABERTA',
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comite_pendencia_reuniao
        FOREIGN KEY (reuniao_id) REFERENCES tb_comite_reuniao(id),
    CONSTRAINT ck_comite_pendencia_status
        CHECK (status IN ('ABERTA', 'EM_ANDAMENTO', 'CONCLUIDA'))
);

CREATE INDEX idx_comite_pendencia_reuniao_status
    ON tb_comite_pendencia(reuniao_id, status);
