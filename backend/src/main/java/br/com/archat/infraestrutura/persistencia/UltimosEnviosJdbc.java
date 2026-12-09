package br.com.archat.infraestrutura.persistencia;

import br.com.archat.aplicacao.porta.UltimosEnvios;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class UltimosEnviosJdbc implements UltimosEnvios {
    private final JdbcTemplate jdbc;

    UltimosEnviosJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Envio> listar(int limite) {
        return jdbc.query("""
                SELECT m.id, m.criada_em, m.atualizada_em, c.nome, NULL, CASE WHEN d.telefone LIKE '%-group' THEN 'grupo-group' ELSE right(d.telefone, 4) END,
                       CASE WHEN m.campanha_id IS NOT NULL THEN 'CAMPANHA' WHEN m.automatica THEN 'AUTOMATICA'
                            ELSE 'ATENDIMENTO' END,
                       m.prioridade, m.status, m.tentativas, m.custo, m.id_externo
                FROM mensagem m
                JOIN conversa cv ON cv.id = m.conversa_id
                JOIN cliente c ON c.id = cv.cliente_id
                JOIN destinatario d ON d.id = cv.destinatario_id
                WHERE m.remetente_tipo <> 'DESTINATARIO' AND NOT m.interna
                ORDER BY m.criada_em DESC
                LIMIT ?""", (rs, i) -> new Envio(rs.getObject(1, java.util.UUID.class), rs.getTimestamp(2).toInstant(),
                rs.getTimestamp(3) == null ? null : rs.getTimestamp(3).toInstant(), rs.getString(4), rs.getString(5),
                rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), rs.getInt(10), rs.getBigDecimal(11),
                rs.getString(12)), limite);
    }
}
