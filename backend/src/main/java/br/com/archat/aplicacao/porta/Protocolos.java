package br.com.archat.aplicacao.porta;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface Protocolos {
    String gerar(UUID atendimentoId, UUID clienteId, Instant agora);

    Optional<String> doAtendimento(UUID atendimentoId);

    Map<UUID, String> dosAtendimentos(Collection<UUID> atendimentoIds);
}
