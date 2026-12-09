package br.com.archat.aplicacao.porta;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface EnvioDeCampanhas {
    void salvar(Envio envio);

    Map<UUID, Envio> buscar(Collection<UUID> campanhaIds);

    record Envio(UUID campanhaId, Instant agendadaPara, int intervaloSegundos, String etiqueta) {
    }
}
