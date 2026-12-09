-- Campanhas fictícias para o relatório Desempenho das campanhas da conta Supermercado São Pedro
-- (cliente 32d33fdf-9f7c-47da-9a95-88fc86f30bb3). Cria 60 contatos "Cliente demo NN" com telefones fictícios
-- (55000000098NN, DDD 00, que não existem) e 6 campanhas em novembro/2026 com mensagens em vários status.
-- Não mexe no saldo nem no extrato da conta: o relatório calcula custo e estorno pelas próprias mensagens.
-- Para remover: ver o bloco "REMOVER" no fim do arquivo.
DO $$
DECLARE
    v_cliente CONSTANT UUID := '32d33fdf-9f7c-47da-9a95-88fc86f30bb3';
    camp RECORD;
    v_conversas UUID[] := ARRAY[]::UUID[];
    v_dest UUID; v_conv UUID; v_msg UUID; v_camp UUID;
    i INT; sorteio DOUBLE PRECISION; v_status TEXT; v_preco NUMERIC; v_quando TIMESTAMPTZ;
BEGIN
    PERFORM setseed(0.42);
    FOR i IN 1..60 LOOP
        v_dest := gen_random_uuid();
        INSERT INTO destinatario (id, cliente_id, nome, telefone, aceita_ofertas, tipo)
        VALUES (v_dest, v_cliente, 'Cliente demo ' || lpad(i::text, 2, '0'), '55000000098' || lpad(i::text, 2, '0'), true, 'CONTATO');
        v_conv := gen_random_uuid();
        INSERT INTO conversa (id, cliente_id, destinatario_id, ultima_mensagem, data_ultima_mensagem, nao_lidas, status_atendimento)
        VALUES (v_conv, v_cliente, v_dest, 'Campanha', '2026-11-01 08:00-03', 0, 'FINALIZADO');
        v_conversas := v_conversas || v_conv;
    END LOOP;

    -- nome, conteúdo, prioridade, destinatários, dia, chance de leitura, chance de entrega, chance de falha
    FOR camp IN SELECT * FROM (VALUES
        ('Ofertas da semana – hortifruti', 'Tomate, alface e banana com até 30% off neste sábado!', 'NORMAL', 60, '2026-11-03', 0.62, 0.90, 0.03),
        ('Açougue de sábado',             'Picanha e costela com preço especial. Só neste sábado!', 'NORMAL', 48, '2026-11-08', 0.55, 0.88, 0.05),
        ('Black Friday São Pedro',        'Black Friday: até 50% em mercearia, bebidas e limpeza!', 'URGENTE', 60, '2026-11-27', 0.78, 0.95, 0.02),
        ('Pão quentinho às 17h',          'Fornada nova de pão francês às 17h. Venha buscar!',     'NORMAL', 35, '2026-11-12', 0.40, 0.85, 0.06),
        ('Aviso: horário de feriado',      'Dia 15/11 abriremos das 8h às 13h.',                    'URGENTE', 52, '2026-11-14', 0.70, 0.93, 0.02),
        ('Cesta de Natal antecipada',     'Encomende sua cesta de Natal com 10% de desconto.',      'NORMAL', 40, '2026-11-20', 0.35, 0.80, 0.08)
    ) AS t(nome, conteudo, prioridade, total, dia, p_lida, p_entregue, p_falha)
    LOOP
        v_camp := gen_random_uuid();
        v_preco := CASE WHEN camp.prioridade = 'URGENTE' THEN 0.50 ELSE 0.25 END;
        INSERT INTO campanha (id, cliente_id, nome, conteudo, prioridade, total_destinatarios, custo_total, criada_em)
        VALUES (v_camp, v_cliente, camp.nome, camp.conteudo, camp.prioridade, camp.total, v_preco * camp.total,
                (camp.dia || ' 09:00-03')::timestamptz);
        FOR i IN 1..camp.total LOOP
            sorteio := random();
            v_status := CASE WHEN sorteio < camp.p_falha THEN 'FALHA'
                             WHEN random() < camp.p_lida THEN 'LIDA'
                             WHEN random() < camp.p_entregue THEN 'ENTREGUE'
                             ELSE 'ENVIADA' END;
            v_quando := (camp.dia || ' 09:00-03')::timestamptz + (i * interval '4 seconds');
            v_msg := gen_random_uuid();
            INSERT INTO mensagem (id, conversa_id, remetente_tipo, conteudo, prioridade, status, custo, tentativas,
                                  criada_em, atualizada_em, campanha_id, id_externo)
            VALUES (v_msg, v_conversas[i], 'CLIENTE', camp.conteudo, camp.prioridade, v_status, v_preco,
                    CASE WHEN v_status = 'FALHA' THEN 3 ELSE 1 END,
                    v_quando, v_quando + (random() * interval '3 hours'), v_camp,
                    CASE WHEN v_status = 'FALHA' THEN NULL ELSE upper(substr(md5(v_msg::text), 1, 20)) END);
        END LOOP;
    END LOOP;
END $$;

-- REMOVER (rodar só se quiser apagar estes dados de exemplo):
-- BEGIN;
-- CREATE TEMP TABLE demo_dest AS SELECT id FROM destinatario
--   WHERE cliente_id = '32d33fdf-9f7c-47da-9a95-88fc86f30bb3' AND telefone LIKE '55000000098%';
-- CREATE TEMP TABLE demo_conv AS SELECT id FROM conversa WHERE destinatario_id IN (SELECT id FROM demo_dest);
-- CREATE TEMP TABLE demo_camp AS SELECT DISTINCT campanha_id AS id FROM mensagem WHERE conversa_id IN (SELECT id FROM demo_conv);
-- DELETE FROM mensagem WHERE conversa_id IN (SELECT id FROM demo_conv);
-- DELETE FROM conversa WHERE id IN (SELECT id FROM demo_conv);
-- DELETE FROM destinatario WHERE id IN (SELECT id FROM demo_dest);
-- DELETE FROM campanha WHERE id IN (SELECT id FROM demo_camp);
-- COMMIT;
