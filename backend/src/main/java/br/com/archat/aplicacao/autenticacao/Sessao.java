package br.com.archat.aplicacao.autenticacao;

import java.time.Instant;
import java.util.UUID;

public record Sessao(Perfil perfil, UUID id, Instant expiraEm) {
    public enum Perfil {
        CLIENTE,
        OPERADOR,
        ADMINISTRADOR
    }
}
