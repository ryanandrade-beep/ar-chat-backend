package br.com.archat.infraestrutura.persistencia;

import br.com.archat.aplicacao.porta.FotosDosContatos;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
class FotosDosContatosJdbc implements FotosDosContatos {
    private final JdbcTemplate jdbc;

    FotosDosContatosJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Foto> buscar(UUID destinatarioId) {
        return jdbc.query("SELECT foto_url, foto_atualizada_em FROM destinatario WHERE id = ? AND foto_atualizada_em IS NOT NULL",
                (rs, i) -> new Foto(rs.getString(1), rs.getTimestamp(2).toInstant()), destinatarioId).stream().findFirst();
    }

    @Override
    public void guardar(UUID destinatarioId, String url, Instant em) {
        jdbc.update("UPDATE destinatario SET foto_url = ?, foto_atualizada_em = ? WHERE id = ?", url, Timestamp.from(em),
                destinatarioId);
    }

    @Override
    public void invalidar(UUID clienteId, String telefone) {
        jdbc.update("UPDATE destinatario SET foto_atualizada_em = NULL WHERE cliente_id = ? AND telefone = ?", clienteId, telefone);
    }
}
