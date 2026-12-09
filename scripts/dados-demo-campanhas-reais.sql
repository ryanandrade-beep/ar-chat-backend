-- Campanhas com cara de promoção real do Supermercado São Pedro (cliente 32d33fdf-9f7c-47da-9a95-88fc86f30bb3).
-- Enviadas aos contatos que aceitam ofertas e já têm conversa, com datas de novembro/2026 (não viram a última
-- mensagem do chat). Não mexe em saldo nem extrato. Para remover: bloco "REMOVER" no fim.
DO $$
DECLARE
    v_cliente CONSTANT UUID := '32d33fdf-9f7c-47da-9a95-88fc86f30bb3';
    camp RECORD; conv RECORD;
    v_camp UUID; v_msg UUID; v_preco NUMERIC; v_quando TIMESTAMPTZ; v_status TEXT; v_total INT; n INT;
BEGIN
    SELECT count(*) INTO v_total FROM conversa c JOIN destinatario d ON d.id = c.destinatario_id
     WHERE c.cliente_id = v_cliente AND d.aceita_ofertas AND d.tipo = 'CONTATO';
    FOR camp IN SELECT * FROM (VALUES
        ('Quarta Verde – Hortifruti',     E'🥬 QUARTA VERDE no São Pedro!\nTomate italiano R$ 5,99/kg · Banana prata R$ 3,49/kg · Alface crespa R$ 1,99 un.\nSó hoje, enquanto durarem os estoques.', 'NORMAL', '2026-11-04 08:30'),
        ('Festival da Picanha',           E'🥩 FESTIVAL DA PICANHA\nPicanha bovina R$ 59,90/kg · Fraldinha R$ 39,90/kg · Linguiça toscana R$ 18,90/kg.\nSexta e sábado no açougue do São Pedro!', 'NORMAL', '2026-11-06 17:00'),
        ('Café da manhã completo',        E'☕ Semana do Café da Manhã\nCafé 500 g R$ 16,90 · Leite integral 1 L R$ 4,79 · Pão francês R$ 12,90/kg.\nVálido de 10 a 15/11.', 'NORMAL', '2026-11-10 07:30'),
        ('Aviso: feriado de 15/11',       E'📢 Horário especial no feriado (15/11): abriremos das 8h às 13h.\nO delivery funciona normalmente pelo WhatsApp.', 'URGENTE', '2026-11-14 10:00'),
        ('Esquenta Black Friday',         E'🔥 ESQUENTA BLACK FRIDAY\nAté 40% OFF em mercearia e limpeza: arroz 5 kg R$ 22,90 · Sabão em pó 1,6 kg R$ 15,90.\nDe 20 a 26/11.', 'NORMAL', '2026-11-20 09:00'),
        ('Black Friday São Pedro – 28/11', E'🖤 É HOJE! BLACK FRIDAY SÃO PEDRO\nCerveja lata 350 ml R$ 2,99 · Azeite 500 ml R$ 24,90 · Coca-Cola 2 L R$ 7,99.\nOfertas válidas só hoje, até as 22h.', 'URGENTE', '2026-11-28 08:00')
    ) AS t(nome, conteudo, prioridade, quando)
    LOOP
        v_camp := gen_random_uuid();
        v_preco := CASE WHEN camp.prioridade = 'URGENTE' THEN 0.50 ELSE 0.25 END;
        INSERT INTO campanha (id, cliente_id, nome, conteudo, prioridade, total_destinatarios, custo_total, criada_em)
        VALUES (v_camp, v_cliente, camp.nome, camp.conteudo, camp.prioridade, v_total, v_preco * v_total, (camp.quando || '-03')::timestamptz);
        n := 0;
        FOR conv IN SELECT c.id FROM conversa c JOIN destinatario d ON d.id = c.destinatario_id
                     WHERE c.cliente_id = v_cliente AND d.aceita_ofertas AND d.tipo = 'CONTATO' ORDER BY d.nome
        LOOP
            n := n + 1;
            v_status := CASE WHEN (n + length(camp.nome)) % 4 = 0 THEN 'ENTREGUE' ELSE 'LIDA' END;
            v_quando := (camp.quando || '-03')::timestamptz + n * interval '6 seconds';
            v_msg := gen_random_uuid();
            INSERT INTO mensagem (id, conversa_id, remetente_tipo, conteudo, prioridade, status, custo, tentativas,
                                  criada_em, atualizada_em, campanha_id, id_externo)
            VALUES (v_msg, conv.id, 'CLIENTE', camp.conteudo, camp.prioridade, v_status, v_preco, 1,
                    v_quando, v_quando + interval '25 minutes', v_camp, upper(substr(md5(v_msg::text), 1, 20)));
        END LOOP;
    END LOOP;
END $$;

-- REMOVER:
-- BEGIN;
-- CREATE TEMP TABLE camp_reais AS SELECT id FROM campanha WHERE cliente_id = '32d33fdf-9f7c-47da-9a95-88fc86f30bb3'
--   AND nome IN ('Quarta Verde – Hortifruti','Festival da Picanha','Café da manhã completo','Aviso: feriado de 15/11','Esquenta Black Friday','Black Friday São Pedro – 28/11');
-- DELETE FROM mensagem WHERE campanha_id IN (SELECT id FROM camp_reais);
-- DELETE FROM campanha WHERE id IN (SELECT id FROM camp_reais);
-- COMMIT;
