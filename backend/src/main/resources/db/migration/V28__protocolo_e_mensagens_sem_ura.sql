-- Protocolo (número do ticket) de cada atendimento: PREFIXO + aammdd + sequência do dia, ex.: SAOP2611270001
CREATE TABLE atendimento_protocolo (
    atendimento_id  UUID         PRIMARY KEY,
    cliente_id      UUID         NOT NULL REFERENCES cliente (id),
    protocolo       VARCHAR(30)  NOT NULL UNIQUE,
    criado_em       TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_atendimento_protocolo_cliente ON atendimento_protocolo (cliente_id, criado_em);

-- Contador atômico por empresa e dia (INSERT ... ON CONFLICT DO UPDATE ... RETURNING)
CREATE TABLE protocolo_sequencia (
    cliente_id  UUID     NOT NULL REFERENCES cliente (id),
    dia         DATE     NOT NULL,
    ultimo      INTEGER  NOT NULL,
    PRIMARY KEY (cliente_id, dia)
);

-- Mensagens usadas quando a URA está desligada (vazio = não envia)
ALTER TABLE configuracao_ura ADD COLUMN mensagem_boas_vindas_sem_ura VARCHAR(1000);
ALTER TABLE configuracao_ura ADD COLUMN mensagem_espera VARCHAR(1000);
