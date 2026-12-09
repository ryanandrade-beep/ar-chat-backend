-- Dados fictícios para o Relatório de Faturamento por Cliente (e para a Fila de envio).
-- Cria 4 empresas de exemplo, cada uma com 3 contatos fictícios (telefones 55000000099xx, DDD 00, que não existem),
-- e mensagens enviadas entre 01/11/2026 e 01/12/2026 com débito (e estorno nas falhas) na tabela transacao.
-- Não mexe em nenhuma empresa existente. Para remover: ver o bloco "REMOVER" no fim do arquivo.
DO $$
DECLARE
    empresa RECORD;
    cli UUID; dest UUID; conv UUID; msg UUID;
    contatos UUID[];
    i INT; n INT; quando TIMESTAMPTZ; urgente BOOLEAN; preco NUMERIC; st TEXT; v_saldo NUMERIC; v_consumo NUMERIC;
BEGIN
    PERFORM setseed(0.2026);
    FOR empresa IN SELECT * FROM (VALUES
        ('Mercado Bom Preço (demo)',     '85280324850', 'PRE_PAGO', 180, 0.15, 500.00),
        ('Padaria Pão Nosso (demo)',     '81904879900', 'PRE_PAGO',  90, 0.05, 200.00),
        ('Hortifruti Verde Vida (demo)', '63712926170', 'POS_PAGO', 140, 0.25, 300.00),
        ('Açougue Boi de Ouro (demo)',   '94127724242', 'POS_PAGO',  60, 0.40, 150.00)
    ) AS t(nome, doc, plano, mensagens, taxa_urgente, valor_inicial)
    LOOP
        cli := gen_random_uuid();
        v_saldo := CASE WHEN empresa.plano = 'PRE_PAGO' THEN empresa.valor_inicial ELSE 0 END;
        v_consumo := 0;
        INSERT INTO cliente (id, nome, documento, tipo_documento, tipo_plano, saldo, limite_mensal, consumo_mes, ativo, criado_em)
        VALUES (cli, empresa.nome, empresa.doc, 'CPF', empresa.plano, v_saldo,
                CASE WHEN empresa.plano = 'POS_PAGO' THEN empresa.valor_inicial ELSE 0 END, 0, true, '2026-10-30 09:00-03');
        INSERT INTO transacao (id, cliente_id, mensagem_id, tipo, valor, saldo_apos, data_hora)
        VALUES (gen_random_uuid(), cli, NULL, CASE WHEN empresa.plano = 'PRE_PAGO' THEN 'CREDITO' ELSE 'AJUSTE_LIMITE' END,
                empresa.valor_inicial, empresa.valor_inicial, '2026-10-30 09:00-03');

        contatos := ARRAY[]::UUID[];
        FOR i IN 1..3 LOOP
            dest := gen_random_uuid();
            INSERT INTO destinatario (id, cliente_id, nome, telefone, aceita_ofertas, tipo)
            VALUES (dest, cli, 'Cliente exemplo ' || i, '55000000099' || lpad((i + 10 * length(empresa.nome) % 90)::text, 2, '0'), true, 'CONTATO');
            conv := gen_random_uuid();
            INSERT INTO conversa (id, cliente_id, destinatario_id, ultima_mensagem, data_ultima_mensagem, nao_lidas, status_atendimento)
            VALUES (conv, cli, dest, 'Ofertas da semana', '2026-12-01 09:00-03', 0, 'FINALIZADO');
            contatos := contatos || conv;
        END LOOP;

        n := empresa.mensagens;
        FOR i IN 1..n LOOP
            quando := timestamptz '2026-11-01 08:00-03' + (random() * interval '30 days');
            urgente := random() < empresa.taxa_urgente;
            preco := CASE WHEN urgente THEN 0.50 ELSE 0.25 END;
            st := CASE WHEN random() < 0.04 THEN 'FALHA'
                       WHEN random() < 0.55 THEN 'LIDA'
                       WHEN random() < 0.75 THEN 'ENTREGUE'
                       ELSE 'ENVIADA' END;
            msg := gen_random_uuid();
            INSERT INTO mensagem (id, conversa_id, remetente_tipo, conteudo, prioridade, status, custo, tentativas,
                                  criada_em, atualizada_em, id_externo)
            VALUES (msg, contatos[1 + floor(random() * 3)::int], 'CLIENTE',
                    CASE WHEN urgente THEN 'Aviso: seu pedido está pronto para retirada.' ELSE 'Confira as ofertas da semana!' END,
                    CASE WHEN urgente THEN 'URGENTE' ELSE 'NORMAL' END, st, preco,
                    CASE WHEN st = 'FALHA' THEN 3 ELSE 1 END,
                    quando, quando + (random() * interval '40 minutes'),
                    CASE WHEN st = 'FALHA' THEN NULL ELSE upper(substr(md5(msg::text), 1, 20)) END);
            IF empresa.plano = 'PRE_PAGO' THEN v_saldo := v_saldo - preco; ELSE v_consumo := v_consumo + preco; END IF;
            INSERT INTO transacao (id, cliente_id, mensagem_id, tipo, valor, saldo_apos, data_hora)
            VALUES (gen_random_uuid(), cli, msg, 'DEBITO', preco,
                    CASE WHEN empresa.plano = 'PRE_PAGO' THEN v_saldo ELSE empresa.valor_inicial - v_consumo END, quando);
            IF st = 'FALHA' THEN
                IF empresa.plano = 'PRE_PAGO' THEN v_saldo := v_saldo + preco; ELSE v_consumo := v_consumo - preco; END IF;
                INSERT INTO transacao (id, cliente_id, mensagem_id, tipo, valor, saldo_apos, data_hora)
                VALUES (gen_random_uuid(), cli, msg, 'ESTORNO', preco,
                        CASE WHEN empresa.plano = 'PRE_PAGO' THEN v_saldo ELSE empresa.valor_inicial - v_consumo END,
                        quando + interval '2 minutes');
            END IF;
        END LOOP;
        UPDATE cliente SET saldo = CASE WHEN empresa.plano = 'PRE_PAGO' THEN v_saldo ELSE 0 END,
                           consumo_mes = CASE WHEN empresa.plano = 'POS_PAGO' THEN v_consumo ELSE 0 END
        WHERE id = cli;
    END LOOP;
END $$;

-- REMOVER (rodar só se quiser apagar estes dados de exemplo):
-- BEGIN;
-- CREATE TEMP TABLE demo_cli AS SELECT id FROM cliente WHERE documento IN ('85280324850','81904879900','63712926170','94127724242');
-- DELETE FROM transacao WHERE cliente_id IN (SELECT id FROM demo_cli);
-- DELETE FROM mensagem WHERE conversa_id IN (SELECT id FROM conversa WHERE cliente_id IN (SELECT id FROM demo_cli));
-- DELETE FROM conversa WHERE cliente_id IN (SELECT id FROM demo_cli);
-- DELETE FROM destinatario WHERE cliente_id IN (SELECT id FROM demo_cli);
-- DELETE FROM cliente WHERE id IN (SELECT id FROM demo_cli);
-- COMMIT;
