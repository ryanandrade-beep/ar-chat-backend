package br.com.archat.aplicacao.porta;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface FotosDosContatos {
    record Foto(String url, Instant atualizadaEm) {
    }

    Optional<Foto> buscar(UUID destinatarioId);

    void guardar(UUID destinatarioId, String url, Instant em);

    void invalidar(UUID clienteId, String telefone);
}
