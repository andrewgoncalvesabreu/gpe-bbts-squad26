UPDATE tb_atividade_projeto
SET descricao = COALESCE(NULLIF(BTRIM(descricao), ''), titulo),
    data_inicio = COALESCE(data_inicio, data_criacao::date)
WHERE descricao IS NULL OR BTRIM(descricao) = '' OR data_inicio IS NULL;

ALTER TABLE tb_atividade_projeto
    ALTER COLUMN descricao SET NOT NULL,
    ALTER COLUMN data_inicio SET NOT NULL;

ALTER TABLE tb_meta_indicador
    ADD CONSTRAINT ck_meta_valor_alvo_positivo CHECK (valor_alvo > 0);
