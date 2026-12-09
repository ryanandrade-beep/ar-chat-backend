package br.com.archat.aplicacao.porta;

public interface EnvioDeEmail {
    void enviar(String para, String assunto, String texto);
}
