package br.com.archat.aplicacao.departamento;

import br.com.archat.aplicacao.porta.DepartamentoRepositorio;
import br.com.archat.aplicacao.porta.MensagemRepositorio;
import br.com.archat.aplicacao.porta.Protocolos;
import br.com.archat.dominio.atendimento.StatusAtendimento;
import br.com.archat.dominio.atendimento.Atendimento;
import br.com.archat.dominio.atendimento.OrigemAtendimento;
import br.com.archat.dominio.conversa.Conversa;
import br.com.archat.dominio.conversa.Destinatario;
import br.com.archat.dominio.departamento.ConfiguracaoUra;
import br.com.archat.dominio.departamento.Departamento;
import br.com.archat.dominio.mensagem.Mensagem;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AtendimentoAutomatico {
    private final DepartamentoRepositorio departamentos;
    private final MensagemRepositorio mensagens;
    private final Protocolos protocolos;

    public AtendimentoAutomatico(DepartamentoRepositorio departamentos, MensagemRepositorio mensagens) {
        this(departamentos, mensagens, null);
    }

    public AtendimentoAutomatico(DepartamentoRepositorio departamentos, MensagemRepositorio mensagens,
                                 Protocolos protocolos) {
        this.departamentos = departamentos;
        this.mensagens = mensagens;
        this.protocolos = protocolos;
    }

    public List<String> aoReceber(Conversa conversa, Destinatario destinatario, Atendimento atendimento,
                                  Mensagem recebida, Instant agora) {
        ConfiguracaoUra ura = departamentos.buscarConfiguracao(conversa.clienteId())
                .orElseGet(() -> ConfiguracaoUra.padrao(conversa.clienteId()));
        if (destinatario.grupo() && ura.ignorarGrupos()) {
            return List.of();
        }
        boolean novoAtendimento = atendimento.origem() == OrigemAtendimento.CLIENTE_FINAL
                && atendimento.mensagensRecebidas() == 1 && atendimento.mensagensEnviadas() == 0;
        String protocolo = protocolos == null ? null : protocolos.doAtendimento(atendimento.id()).orElse(null);
        if (!ura.ativa()) {
            return registrar(conversa, semUra(ura, destinatario, atendimento, novoAtendimento, protocolo), agora);
        }
        List<Departamento> opcoes = departamentos.listarPorCliente(conversa.clienteId()).stream()
                .filter(Departamento::noMenuDaUra)
                .sorted(Comparator.comparing(Departamento::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
        if (opcoes.isEmpty()) {
            return List.of();
        }
        List<String> respostas = new ArrayList<>();
        if (novoAtendimento) {
            conversa.iniciarUra();
            respostas.add(ura.boasVindas(destinatario.nome(), protocolo));
            respostas.add(ura.menu(opcoes));
        } else if (conversa.aguardandoUra()) {
            var escolhido = ConfiguracaoUra.escolha(recebida.conteudo(), opcoes);
            if (escolhido.isPresent()) {
                conversa.definirDepartamento(escolhido.get().id());
                respostas.add("Certo! Você será atendido pelo departamento " + escolhido.get().nome()
                        + ". Aguarde um momento, por favor.");
            } else if (conversa.registrarTentativaInvalida() >= ura.maximoTentativas()) {
                conversa.definirDepartamento(ura.departamentoPadraoId() != null ? ura.departamentoPadraoId()
                        : departamentos.garantirGeral(conversa.clienteId()).id());
                respostas.add("Vamos te encaminhar para um de nossos atendentes. Aguarde um momento, por favor.");
            } else {
                respostas.add("Não entendi a opção. " + ura.menu(opcoes));
            }
        }
        return registrar(conversa, respostas, agora);
    }

    private static List<String> semUra(ConfiguracaoUra ura, Destinatario destinatario, Atendimento atendimento,
                                       boolean novoAtendimento, String protocolo) {
        String texto = novoAtendimento ? ura.boasVindasSemUra(destinatario.nome(), protocolo)
                : atendimento.status() == StatusAtendimento.AGUARDANDO ? ura.espera(destinatario.nome(), protocolo)
                : "";
        return texto.isBlank() ? List.of() : List.of(texto);
    }

    private List<String> registrar(Conversa conversa, List<String> respostas, Instant agora) {
        List<String> enviadas = respostas.stream().filter(t -> t != null && !t.isBlank()).toList();
        for (String texto : enviadas) {
            Mensagem automatica = Mensagem.automatica(conversa.id(), texto, agora);
            mensagens.salvar(automatica);
            conversa.registrar(automatica);
        }
        return enviadas;
    }
}
