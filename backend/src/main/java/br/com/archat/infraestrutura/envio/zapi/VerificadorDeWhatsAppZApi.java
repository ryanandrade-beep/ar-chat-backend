package br.com.archat.infraestrutura.envio.zapi;

import br.com.archat.aplicacao.excecao.CanalIndisponivelException;
import br.com.archat.aplicacao.porta.VerificadorDeWhatsApp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.Optional;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "archat.envio.provedor", havingValue = "zapi")
class VerificadorDeWhatsAppZApi implements VerificadorDeWhatsApp {
    private static final Logger log = LoggerFactory.getLogger(VerificadorDeWhatsAppZApi.class);

    private final ClienteZApi zapi;
    private final InstanciasZApi instancias;

    VerificadorDeWhatsAppZApi(ClienteZApi zapi, InstanciasZApi instancias) {
        this.zapi = zapi;
        this.instancias = instancias;
    }

    @Override
    public Optional<Boolean> existe(UUID clienteId, String telefone) {
        if (telefone == null || telefone.isBlank() || telefone.contains("-")) {
            return Optional.empty();
        }
        try {
            Boolean existe = zapi.telefoneExiste(instancias.da(clienteId), EnvioMensagemZApi.comDdi(telefone));
            return Optional.ofNullable(existe);
        } catch (RestClientException | CanalIndisponivelException | IllegalStateException e) {
            log.warn("Não foi possível conferir na Z-API se {} tem WhatsApp: {}", telefone, e.getMessage());
            return Optional.empty();
        }
    }
}
