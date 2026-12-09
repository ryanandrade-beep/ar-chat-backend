package br.com.archat.infraestrutura.fila;

import br.com.archat.aplicacao.porta.MetricasFila;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

@Component
class MetricasFilaEmMemoria implements MetricasFila {
    private final AtomicLong enviadas = new AtomicLong();
    private final AtomicLong falhasTemporarias = new AtomicLong();
    private final AtomicLong falhasDefinitivas = new AtomicLong();
    private final AtomicLong esperaTotalMs = new AtomicLong();

    MetricasFilaEmMemoria(org.springframework.beans.factory.ObjectProvider<org.springframework.jdbc.core.JdbcTemplate> jdbc) {
        org.springframework.jdbc.core.JdbcTemplate banco = jdbc.getIfAvailable();
        if (banco == null) return;
        try {
            banco.query("""
                    SELECT count(*) FILTER (WHERE status IN ('ENVIADA','ENTREGUE','LIDA')),
                           coalesce(sum(greatest(tentativas - 1, 0)), 0),
                           count(*) FILTER (WHERE status = 'FALHA')
                    FROM mensagem WHERE remetente_tipo <> 'DESTINATARIO'""", rs -> {
                enviadas.set(rs.getLong(1));
                falhasTemporarias.set(rs.getLong(2));
                falhasDefinitivas.set(rs.getLong(3));
            });
        } catch (RuntimeException e) {
        }
    }

    @Override
    public void registrarEnvio(Duration esperaNaFila) {
        enviadas.incrementAndGet();
        esperaTotalMs.addAndGet(Math.max(0, esperaNaFila.toMillis()));
    }

    @Override
    public void registrarFalhaTemporaria() {
        falhasTemporarias.incrementAndGet();
    }

    @Override
    public void registrarFalhaDefinitiva() {
        falhasDefinitivas.incrementAndGet();
    }

    @Override
    public Contadores contadores() {
        long total = enviadas.get();
        Duration esperaMedia = total == 0 ? Duration.ZERO : Duration.ofMillis(esperaTotalMs.get() / total);
        return new Contadores(total, falhasTemporarias.get(), falhasDefinitivas.get(), esperaMedia);
    }
}
