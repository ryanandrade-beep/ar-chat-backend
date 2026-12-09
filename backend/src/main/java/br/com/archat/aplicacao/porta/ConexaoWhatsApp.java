package br.com.archat.aplicacao.porta;

import java.util.List;
import java.util.UUID;

public interface ConexaoWhatsApp {
    SituacaoConexao situacao(UUID clienteId);

    String qrCode(UUID clienteId);

    String codigoPorTelefone(UUID clienteId, String telefone);

    void marcarComoLida(UUID clienteId, String telefoneOuGrupo, String idExterno);

    default java.util.Optional<String> fotoDoPerfil(UUID clienteId, String telefoneOuGrupo) {
        return java.util.Optional.empty();
    }

    default String criarGrupo(UUID clienteId, String nome, List<String> telefones) {
        throw new br.com.archat.dominio.excecao.RegraDeNegocioException("Este canal não permite criar grupos");
    }

    void enviarAvisoDoSistema(UUID clienteId, String telefone, String texto);

    void desconectar(UUID clienteId);

    List<GrupoWhatsApp> listarGrupos(UUID clienteId, int pagina, int tamanhoPagina);

    List<ContatoWhatsApp> listarContatos(UUID clienteId, int pagina, int tamanhoPagina);

    record GrupoWhatsApp(String id, String nome) {
    }

    record ContatoWhatsApp(String telefone, String nome) {
    }

    record SituacaoConexao(String provedor, boolean conectado, boolean celularOnline, String detalhe) {
    }
}
