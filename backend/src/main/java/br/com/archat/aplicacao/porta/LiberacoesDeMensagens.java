package br.com.archat.aplicacao.porta;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LiberacoesDeMensagens {
    void agendar(UUID mensagemId, Instant liberarEm);

    List<UUID> vencidas(Instant agora, int limite);

    void remover(UUID mensagemId);

    boolean existe(UUID mensagemId);
}
