package br.com.archat.aplicacao.porta;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UltimosEnvios {
    record Envio(UUID id, Instant criadaEm, Instant atualizadaEm, String empresa, String destinatario, String telefone,
                 String origem, String prioridade, String status, int tentativas, BigDecimal custo, String idExterno) {
    }

    List<Envio> listar(int limite);
}
