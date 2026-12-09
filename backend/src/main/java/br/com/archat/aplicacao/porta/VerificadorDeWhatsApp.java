package br.com.archat.aplicacao.porta;

import java.util.Optional;
import java.util.UUID;

public interface VerificadorDeWhatsApp {
    Optional<Boolean> existe(UUID clienteId, String telefone);
}
