package br.com.archat.aplicacao.porta;

public interface EnvioDeWebhook {
    Resposta enviar(String url, String segredo, String idEnvio, String evento, String corpoJson);

    record Resposta(boolean sucesso, Integer httpStatus, String resumo) {
    }
}
