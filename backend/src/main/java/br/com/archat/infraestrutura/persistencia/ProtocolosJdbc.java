package br.com.archat.infraestrutura.persistencia;

import br.com.archat.aplicacao.porta.Protocolos;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
class ProtocolosJdbc implements Protocolos {
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("yyMMdd");

    private final JdbcTemplate jdbc;

    ProtocolosJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public String gerar(UUID atendimentoId, UUID clienteId, Instant agora) {
        Optional<String> existente = doAtendimento(atendimentoId);
        if (existente.isPresent()) {
            return existente.get();
        }
        LocalDate dia = agora.atZone(FUSO).toLocalDate();
        Integer sequencia = jdbc.queryForObject("""
                INSERT INTO protocolo_sequencia (cliente_id, dia, ultimo) VALUES (?, ?, 1)
                ON CONFLICT (cliente_id, dia) DO UPDATE SET ultimo = protocolo_sequencia.ultimo + 1
                RETURNING ultimo""", Integer.class, clienteId, Date.valueOf(dia));
        String nome = jdbc.queryForObject("SELECT nome FROM cliente WHERE id = ?", String.class, clienteId);
        String protocolo = prefixo(nome) + dia.format(DATA) + String.format("%04d", sequencia);
        jdbc.update("INSERT INTO atendimento_protocolo (atendimento_id, cliente_id, protocolo, criado_em) VALUES (?, ?, ?, ?)",
                atendimentoId, clienteId, protocolo, Timestamp.from(agora));
        return protocolo;
    }

    @Override
    public Optional<String> doAtendimento(UUID atendimentoId) {
        List<String> r = jdbc.queryForList("SELECT protocolo FROM atendimento_protocolo WHERE atendimento_id = ?",
                String.class, atendimentoId);
        return r.stream().findFirst();
    }

    @Override
    public Map<UUID, String> dosAtendimentos(Collection<UUID> atendimentoIds) {
        Map<UUID, String> resultado = new HashMap<>();
        if (atendimentoIds.isEmpty()) {
            return resultado;
        }
        String marcadores = String.join(",", atendimentoIds.stream().map(id -> "?").toList());
        jdbc.query("SELECT atendimento_id, protocolo FROM atendimento_protocolo WHERE atendimento_id IN (" + marcadores + ")",
                rs -> { resultado.put(rs.getObject(1, UUID.class), rs.getString(2)); }, atendimentoIds.toArray());
        return resultado;
    }

    static String prefixo(String nomeDaEmpresa) {
        String semAcento = Normalizer.normalize(nomeDaEmpresa == null ? "" : nomeDaEmpresa, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT).strip();
        String primeira = semAcento.split("\\s+")[0].replaceAll("[^A-Z]", "");
        if (primeira.isEmpty()) {
            primeira = semAcento.replaceAll("[^A-Z]", "");
        }
        return primeira.isEmpty() ? "AR" : primeira.substring(0, Math.min(6, primeira.length()));
    }
}
