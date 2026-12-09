package br.com.archat.aplicacao.atendimento;

import br.com.archat.aplicacao.porta.AtendimentoRepositorio;
import br.com.archat.aplicacao.porta.Protocolos;
import br.com.archat.dominio.atendimento.Atendimento;
import br.com.archat.dominio.conversa.Conversa;

import java.time.Instant;

public class RegistroDeAtendimento {
    private final AtendimentoRepositorio atendimentos;
    private final Protocolos protocolos;

    public RegistroDeAtendimento(AtendimentoRepositorio atendimentos) {
        this(atendimentos, null);
    }

    public RegistroDeAtendimento(AtendimentoRepositorio atendimentos, Protocolos protocolos) {
        this.atendimentos = atendimentos;
        this.protocolos = protocolos;
    }

    public Atendimento aoResponder(Conversa conversa, Instant agora) {
        Atendimento atendimento = atendimentos.buscarAbertoDaConversa(conversa.id())
                .map(aberto -> {
                    aberto.registrarEnvio(agora);
                    return aberto;
                })
                .orElseGet(() -> Atendimento.abertoPelaEmpresa(conversa.id(), conversa.clienteId(), agora));
        return salvar(conversa, atendimento);
    }

    public Atendimento aoReceber(Conversa conversa, Instant agora) {
        Atendimento atendimento = atendimentos.buscarAbertoDaConversa(conversa.id())
                .map(aberto -> {
                    aberto.registrarRecebimento();
                    return aberto;
                })
                .orElseGet(() -> Atendimento.abertoPeloClienteFinal(conversa.id(), conversa.clienteId(), agora));
        return salvar(conversa, atendimento);
    }

    private Atendimento salvar(Conversa conversa, Atendimento atendimento) {
        atendimentos.salvar(atendimento);
        if (protocolos != null) {
            protocolos.gerar(atendimento.id(), atendimento.clienteId(), atendimento.abertoEm());
        }
        conversa.atualizarStatusAtendimento(atendimento.status());
        return atendimento;
    }
}
