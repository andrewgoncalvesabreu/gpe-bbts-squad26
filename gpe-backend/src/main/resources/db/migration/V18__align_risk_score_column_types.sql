ALTER TABLE tb_risco_parceria
    ALTER COLUMN probabilidade TYPE INTEGER USING probabilidade::INTEGER,
    ALTER COLUMN impacto TYPE INTEGER USING impacto::INTEGER;
