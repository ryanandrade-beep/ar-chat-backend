package br.com.archat.aplicacao.porta;

import java.util.function.Supplier;

public interface UnidadeDeTrabalho {
    <T> T executar(Supplier<T> bloco);

    default void executar(Runnable bloco) {
        executar(() -> {
            bloco.run();
            return null;
        });
    }
}
