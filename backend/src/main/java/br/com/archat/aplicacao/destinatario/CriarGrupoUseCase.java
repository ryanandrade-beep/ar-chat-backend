package br.com.archat.aplicacao.destinatario;

import br.com.archat.aplicacao.porta.ConexaoWhatsApp;
import br.com.archat.aplicacao.porta.DestinatarioRepositorio;
import br.com.archat.aplicacao.porta.UnidadeDeTrabalho;
import br.com.archat.dominio.conversa.Destinatario;
import br.com.archat.dominio.conversa.TipoDestinatario;
import br.com.archat.dominio.excecao.RegraDeNegocioException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

public class CriarGrupoUseCase {
    public static final int MAXIMO_DE_MEMBROS = 256;

    private final ConexaoWhatsApp conexao;
    private final DestinatarioRepositorio destinatarios;
    private final UnidadeDeTrabalho unidadeDeTrabalho;

    public CriarGrupoUseCase(ConexaoWhatsApp conexao, DestinatarioRepositorio destinatarios,
                             UnidadeDeTrabalho unidadeDeTrabalho) {
        this.conexao = conexao;
        this.destinatarios = destinatarios;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
    }

    public Destinatario criar(UUID clienteId, String nome, List<UUID> membros, boolean aceitaOfertas) {
        String nomeDoGrupo = nome == null ? "" : nome.strip();
        if (nomeDoGrupo.isEmpty()) {
            throw new RegraDeNegocioException("Informe o nome do grupo");
        }
        if (nomeDoGrupo.length() > 100) {
            throw new RegraDeNegocioException("O nome do grupo pode ter no máximo 100 caracteres");
        }
        if (membros == null || membros.isEmpty()) {
            throw new RegraDeNegocioException("Escolha ao menos um contato para o grupo");
        }
        LinkedHashSet<UUID> unicos = new LinkedHashSet<>(membros);
        if (unicos.size() > MAXIMO_DE_MEMBROS) {
            throw new RegraDeNegocioException("O grupo pode ter no máximo " + MAXIMO_DE_MEMBROS + " contatos");
        }
        List<String> telefones = unicos.stream()
                .map(id -> destinatarios.buscarPorId(id)
                        .filter(d -> d.pertenceA(clienteId) && !d.grupo())
                        .orElseThrow(() -> new RegraDeNegocioException("Contato não encontrado entre os seus contatos")))
                .map(Destinatario::telefone)
                .toList();

        String idDoGrupo = conexao.criarGrupo(clienteId, nomeDoGrupo, telefones);
        Destinatario grupo = Destinatario.novo(clienteId, TipoDestinatario.GRUPO, nomeDoGrupo, idDoGrupo, aceitaOfertas);
        return unidadeDeTrabalho.executar(() -> {
            destinatarios.salvar(grupo);
            return grupo;
        });
    }
}
