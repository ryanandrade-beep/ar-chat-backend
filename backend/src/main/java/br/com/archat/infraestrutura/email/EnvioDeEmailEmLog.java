package br.com.archat.infraestrutura.email;

import br.com.archat.aplicacao.porta.EnvioDeEmail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class EnvioDeEmailEmLog implements EnvioDeEmail {
    private static final Logger log = LoggerFactory.getLogger(EnvioDeEmailEmLog.class);

    @Override
    public void enviar(String para, String assunto, String texto) {
        log.info("E-mail para {} | {} | {}", para, assunto, texto);
    }
}
