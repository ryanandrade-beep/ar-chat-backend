package br.com.archat.aplicacao.excecao;

public class CanalIndisponivelException extends RuntimeException {
    public CanalIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
