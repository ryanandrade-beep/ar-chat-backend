package br.com.archat.infraestrutura.envio;

import br.com.archat.aplicacao.porta.VerificadorDeWhatsApp;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "archat.envio.provedor", havingValue = "simulado", matchIfMissing = true)
class VerificadorDeWhatsAppSimulado implements VerificadorDeWhatsApp {
    @Override
    public Optional<Boolean> existe(UUID clienteId, String telefone) {
        return Optional.empty();
    }
}
