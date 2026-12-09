package br.com.archat.aplicacao.porta;

import java.time.Duration;

public interface MetricasFila {
    void registrarEnvio(Duration esperaNaFila);

    void registrarFalhaTemporaria();

    void registrarFalhaDefinitiva();

    Contadores contadores();

    record Contadores(long enviadas, long falhasTemporarias, long falhasDefinitivas, Duration esperaMedia) {
    }
}
