package br.com.archat.aplicacao.porta;

import br.com.archat.dominio.mensagem.Prioridade;
import br.com.archat.dominio.mensagem.StatusMensagem;

import java.util.UUID;

public record FiltroMensagens(UUID clienteId, UUID conversaId, StatusMensagem status, Prioridade prioridade) {
}
