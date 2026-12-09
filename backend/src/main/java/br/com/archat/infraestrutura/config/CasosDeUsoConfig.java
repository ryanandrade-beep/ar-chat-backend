package br.com.archat.infraestrutura.config;

import br.com.archat.aplicacao.administrador.GerenciarAdministradoresUseCase;
import br.com.archat.aplicacao.arquivo.GuardarArquivoUseCase;
import br.com.archat.aplicacao.atendimento.AtendimentoEmEquipeUseCase;
import br.com.archat.aplicacao.atendimento.GerenciarAtendimentoUseCase;
import br.com.archat.aplicacao.atendimento.ReceberMensagemUseCase;
import br.com.archat.aplicacao.atendimento.RegistroDeAtendimento;
import br.com.archat.aplicacao.autenticacao.AutenticarAdministradorUseCase;
import br.com.archat.aplicacao.atendimento.ConsultarHistoricoDoAtendimentoUseCase;
import br.com.archat.aplicacao.autenticacao.AutenticarClienteUseCase;
import br.com.archat.aplicacao.campanha.ConsultarCampanhasUseCase;
import br.com.archat.aplicacao.campanha.DispararCampanhaUseCase;
import br.com.archat.aplicacao.campanha.LiberarMensagensAgendadasUseCase;
import br.com.archat.aplicacao.destinatario.GerenciarEtiquetasUseCase;
import br.com.archat.aplicacao.porta.EnvioDeCampanhas;
import br.com.archat.aplicacao.porta.EtiquetasDosContatos;
import br.com.archat.aplicacao.porta.LiberacoesDeMensagens;
import br.com.archat.aplicacao.canal.ListarCanaisUseCase;
import br.com.archat.aplicacao.cliente.AtualizarClienteUseCase;
import br.com.archat.aplicacao.cliente.CadastrarClienteUseCase;
import br.com.archat.aplicacao.cliente.ConsultarClientesUseCase;
import br.com.archat.aplicacao.cliente.ConsultarExtratoUseCase;
import br.com.archat.aplicacao.cliente.GerenciarFinanceiroUseCase;
import br.com.archat.aplicacao.cliente.ReiniciarConsumoMensalUseCase;
import br.com.archat.aplicacao.conta.CadastrarContaUseCase;
import br.com.archat.aplicacao.conta.RecuperarSenhaUseCase;
import br.com.archat.aplicacao.conversa.ConsultarConversasUseCase;
import br.com.archat.aplicacao.departamento.AtendimentoAutomatico;
import br.com.archat.aplicacao.departamento.GerenciarDepartamentosUseCase;
import br.com.archat.aplicacao.departamento.GarantirDepartamentoGeralUseCase;
import br.com.archat.aplicacao.destinatario.GerenciarDestinatariosUseCase;
import br.com.archat.aplicacao.entrega.GerenciarEntregasUseCase;
import br.com.archat.aplicacao.auditoria.ConsultarAuditoriaUseCase;
import br.com.archat.aplicacao.auditoria.RegistrarAuditoriaUseCase;
import br.com.archat.aplicacao.integracao.DespacharIntegracoesUseCase;
import br.com.archat.aplicacao.integracao.GerenciarIntegracaoUseCase;
import br.com.archat.aplicacao.porta.AuditoriaRepositorio;
import br.com.archat.aplicacao.porta.CatalogoWhatsApp;
import br.com.archat.aplicacao.porta.EnvioDeWebhook;
import br.com.archat.aplicacao.porta.IntegracaoRepositorio;
import br.com.archat.aplicacao.porta.NotificadorDeIntegracao;
import br.com.archat.aplicacao.porta.ConexaoWhatsApp;
import br.com.archat.aplicacao.porta.EntregaRepositorio;
import br.com.archat.aplicacao.destinatario.ImportarContatosUseCase;
import br.com.archat.aplicacao.destinatario.CriarGrupoUseCase;
import br.com.archat.aplicacao.mensagem.AtualizarStatusPeloCanalUseCase;
import br.com.archat.aplicacao.mensagem.ConfirmarRecebimentoUseCase;
import br.com.archat.aplicacao.mensagem.ConsultarMensagensUseCase;
import br.com.archat.aplicacao.mensagem.EnviarMensagemUseCase;
import br.com.archat.aplicacao.mensagem.ProcessarMensagemUseCase;
import br.com.archat.aplicacao.mensagem.RecuperarFilaUseCase;
import br.com.archat.aplicacao.monitoramento.MonitorarFilaUseCase;
import br.com.archat.aplicacao.operador.ConsultarEquipeUseCase;
import br.com.archat.aplicacao.operador.GerenciarDepartamentosDoOperadorUseCase;
import br.com.archat.aplicacao.porta.DepartamentosDosOperadores;
import br.com.archat.aplicacao.operador.GerenciarOperadoresUseCase;
import br.com.archat.aplicacao.plano.GerenciarPlanosUseCase;
import br.com.archat.aplicacao.plano.PlanoDoCliente;
import br.com.archat.aplicacao.porta.AdministradorRepositorio;
import br.com.archat.aplicacao.porta.ArquivoRepositorio;
import br.com.archat.aplicacao.porta.AssinaturaRepositorio;
import br.com.archat.aplicacao.porta.AtendimentoRepositorio;
import br.com.archat.aplicacao.porta.CampanhaRepositorio;
import br.com.archat.aplicacao.porta.ClienteRepositorio;
import br.com.archat.aplicacao.porta.CodificadorSenha;
import br.com.archat.aplicacao.porta.ContaDeAcessoRepositorio;
import br.com.archat.aplicacao.porta.ConversaRepositorio;
import br.com.archat.aplicacao.porta.DepartamentoRepositorio;
import br.com.archat.aplicacao.porta.DestinatarioRepositorio;
import br.com.archat.aplicacao.porta.EnvioDeEmail;
import br.com.archat.aplicacao.porta.EnvioMensagemGateway;
import br.com.archat.aplicacao.porta.InstanciaWhatsAppRepositorio;
import br.com.archat.aplicacao.porta.MensagemRepositorio;
import br.com.archat.aplicacao.porta.MetricasFila;
import br.com.archat.aplicacao.porta.OperadorRepositorio;
import br.com.archat.aplicacao.porta.ParticipanteRepositorio;
import br.com.archat.aplicacao.porta.PlanoRepositorio;
import br.com.archat.aplicacao.porta.ServicoToken;
import br.com.archat.aplicacao.porta.TransacaoRepositorio;
import br.com.archat.aplicacao.porta.UnidadeDeTrabalho;
import br.com.archat.aplicacao.porta.Protocolos;
import br.com.archat.aplicacao.porta.VerificadorDeWhatsApp;
import br.com.archat.aplicacao.relatorio.PainelDoGestorUseCase;
import br.com.archat.aplicacao.relatorio.RelatorioAtendimentosUseCase;
import br.com.archat.aplicacao.relatorio.RelatorioCampanhasUseCase;
import br.com.archat.aplicacao.relatorio.RelatorioFaturamentoUseCase;
import br.com.archat.aplicacao.whatsapp.GerenciarConexaoWhatsAppUseCase;
import br.com.archat.aplicacao.whatsapp.VincularInstanciaUseCase;
import br.com.archat.infraestrutura.fila.FilaMensagensEmMemoria;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableConfigurationProperties(ArChatPropriedades.class)
class CasosDeUsoConfig {
    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }

    @Bean
    FilaMensagensEmMemoria filaMensagens(ArChatPropriedades propriedades) {
        return new FilaMensagensEmMemoria(propriedades.fila().urgentesSeguidas());
    }

    @Bean
    AutenticarClienteUseCase autenticarCliente(ClienteRepositorio clientes, ServicoToken tokens, Clock relogio,
                                               ArChatPropriedades propriedades, ContaDeAcessoRepositorio contas,
                                               CodificadorSenha codificador, OperadorRepositorio operadores) {
        return new AutenticarClienteUseCase(clientes, tokens, relogio, propriedades.token().validade(), contas,
                codificador, operadores);
    }

    @Bean
    ConsultarEquipeUseCase consultarEquipe(ContaDeAcessoRepositorio contas, OperadorRepositorio operadores) {
        return new ConsultarEquipeUseCase(contas, operadores);
    }

    @Bean
    GerenciarOperadoresUseCase gerenciarOperadores(OperadorRepositorio operadores, ContaDeAcessoRepositorio contas,
                                                   CodificadorSenha codificador, UnidadeDeTrabalho unidadeDeTrabalho,
                                                   Clock relogio, PlanoDoCliente planos) {
        return new GerenciarOperadoresUseCase(operadores, contas, codificador, unidadeDeTrabalho, relogio, planos);
    }

    @Bean
    PlanoDoCliente planoDoCliente(AssinaturaRepositorio assinaturas, PlanoRepositorio planos) {
        return new PlanoDoCliente(assinaturas, planos);
    }

    @Bean
    GerenciarPlanosUseCase gerenciarPlanos(PlanoRepositorio planos, AssinaturaRepositorio assinaturas,
                                           ClienteRepositorio clientes, TransacaoRepositorio transacoes,
                                           OperadorRepositorio operadores, UnidadeDeTrabalho unidadeDeTrabalho,
                                           Clock relogio) {
        return new GerenciarPlanosUseCase(planos, assinaturas, clientes, transacoes, operadores, unidadeDeTrabalho, relogio);
    }

    @Bean
    CadastrarContaUseCase cadastrarConta(ClienteRepositorio clientes, ContaDeAcessoRepositorio contas,
                                         CodificadorSenha codificador, ServicoToken tokens,
                                         UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio,
                                         ArChatPropriedades propriedades) {
        return new CadastrarContaUseCase(clientes, contas, codificador, tokens, unidadeDeTrabalho, relogio,
                propriedades.token().validade());
    }

    @Bean
    RecuperarSenhaUseCase recuperarSenha(ContaDeAcessoRepositorio contas, CodificadorSenha codificador,
                                         EnvioDeEmail email, ConexaoWhatsApp whatsapp,
                                         UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new RecuperarSenhaUseCase(contas, codificador, email, whatsapp, unidadeDeTrabalho, relogio);
    }

    @Bean
    AutenticarAdministradorUseCase autenticarAdministrador(AdministradorRepositorio administradores,
                                                           CodificadorSenha codificador, ServicoToken tokens,
                                                           Clock relogio, ArChatPropriedades propriedades) {
        return new AutenticarAdministradorUseCase(administradores, codificador, tokens, relogio,
                propriedades.token().validade());
    }

    @Bean
    CadastrarClienteUseCase cadastrarCliente(ClienteRepositorio clientes, TransacaoRepositorio transacoes,
                                             UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new CadastrarClienteUseCase(clientes, transacoes, unidadeDeTrabalho, relogio);
    }

    @Bean
    AtualizarClienteUseCase atualizarCliente(ClienteRepositorio clientes, UnidadeDeTrabalho unidadeDeTrabalho) {
        return new AtualizarClienteUseCase(clientes, unidadeDeTrabalho);
    }

    @Bean
    ConsultarClientesUseCase consultarClientes(ClienteRepositorio clientes) {
        return new ConsultarClientesUseCase(clientes);
    }

    @Bean
    ConsultarExtratoUseCase consultarExtrato(TransacaoRepositorio transacoes, Clock relogio) {
        return new ConsultarExtratoUseCase(transacoes, relogio);
    }

    @Bean
    CriarGrupoUseCase criarGrupo(ConexaoWhatsApp conexao, DestinatarioRepositorio destinatarios,
                                 UnidadeDeTrabalho unidadeDeTrabalho) {
        return new CriarGrupoUseCase(conexao, destinatarios, unidadeDeTrabalho);
    }

    @Bean
    ImportarContatosUseCase importarContatos(ConexaoWhatsApp conexao, DestinatarioRepositorio destinatarios,
                                             UnidadeDeTrabalho unidadeDeTrabalho) {
        return new ImportarContatosUseCase(conexao, destinatarios, unidadeDeTrabalho);
    }

    @Bean
    GerenciarFinanceiroUseCase gerenciarFinanceiro(ClienteRepositorio clientes, TransacaoRepositorio transacoes,
                                                   UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new GerenciarFinanceiroUseCase(clientes, transacoes, unidadeDeTrabalho, relogio);
    }

    @Bean
    ReiniciarConsumoMensalUseCase reiniciarConsumoMensal(ClienteRepositorio clientes,
                                                         UnidadeDeTrabalho unidadeDeTrabalho) {
        return new ReiniciarConsumoMensalUseCase(clientes, unidadeDeTrabalho);
    }

    @Bean
    GerenciarDestinatariosUseCase gerenciarDestinatarios(DestinatarioRepositorio destinatarios,
                                                         MensagemRepositorio mensagens,
                                                         UnidadeDeTrabalho unidadeDeTrabalho,
                                                         VerificadorDeWhatsApp whatsapp) {
        return new GerenciarDestinatariosUseCase(destinatarios, mensagens, unidadeDeTrabalho, whatsapp);
    }

    @Bean
    GerenciarAdministradoresUseCase gerenciarAdministradores(AdministradorRepositorio administradores,
                                                             CodificadorSenha codificador,
                                                             UnidadeDeTrabalho unidadeDeTrabalho) {
        return new GerenciarAdministradoresUseCase(administradores, codificador, unidadeDeTrabalho);
    }

    @Bean
    ConsultarConversasUseCase consultarConversas(ConversaRepositorio conversas, DestinatarioRepositorio destinatarios) {
        return new ConsultarConversasUseCase(conversas, destinatarios);
    }

    @Bean
    EnviarMensagemUseCase enviarMensagem(ClienteRepositorio clientes, DestinatarioRepositorio destinatarios,
                                         ConversaRepositorio conversas, MensagemRepositorio mensagens,
                                         TransacaoRepositorio transacoes, FilaMensagensEmMemoria fila,
                                         UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio,
                                         ArChatPropriedades propriedades, RegistroDeAtendimento atendimentos,
                                         PlanoDoCliente planos) {
        return new EnviarMensagemUseCase(clientes, destinatarios, conversas, mensagens, transacoes, fila,
                unidadeDeTrabalho, relogio, propriedades.fila().tempoEstimadoPorMensagem(), atendimentos, planos);
    }

    @Bean
    ProcessarMensagemUseCase processarMensagem(MensagemRepositorio mensagens, ConversaRepositorio conversas,
                                               DestinatarioRepositorio destinatarios, ClienteRepositorio clientes, TransacaoRepositorio transacoes,
                                               FilaMensagensEmMemoria fila, EnvioMensagemGateway envio,
                                               MetricasFila metricas, UnidadeDeTrabalho unidadeDeTrabalho,
                                               Clock relogio, ArChatPropriedades propriedades) {
        return new ProcessarMensagemUseCase(mensagens, conversas, destinatarios, clientes, transacoes, fila, envio, metricas,
                unidadeDeTrabalho, relogio, propriedades.fila().maximoTentativas());
    }

    @Bean
    ConsultarMensagensUseCase consultarMensagens(MensagemRepositorio mensagens, ConversaRepositorio conversas) {
        return new ConsultarMensagensUseCase(mensagens, conversas);
    }

    @Bean
    ConfirmarRecebimentoUseCase confirmarRecebimento(MensagemRepositorio mensagens,
                                                     UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new ConfirmarRecebimentoUseCase(mensagens, unidadeDeTrabalho, relogio);
    }

    @Bean
    RecuperarFilaUseCase recuperarFila(MensagemRepositorio mensagens, FilaMensagensEmMemoria fila,
                                       UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio,
                                       LiberacoesDeMensagens liberacoes) {
        return new RecuperarFilaUseCase(mensagens, fila, unidadeDeTrabalho, relogio, liberacoes);
    }

    @Bean
    ZoneId fusoDosRelatorios() {
        return ZoneId.of("America/Sao_Paulo");
    }

    @Bean
    RelatorioAtendimentosUseCase relatorioAtendimentos(AtendimentoRepositorio atendimentos, ConversaRepositorio conversas,
                                                       DestinatarioRepositorio destinatarios, ZoneId fuso) {
        return new RelatorioAtendimentosUseCase(atendimentos, conversas, destinatarios, fuso);
    }

    @Bean
    RegistroDeAtendimento registroDeAtendimento(AtendimentoRepositorio atendimentos, Protocolos protocolos) {
        return new RegistroDeAtendimento(atendimentos, protocolos);
    }

    @Bean
    GerenciarAtendimentoUseCase gerenciarAtendimento(ConversaRepositorio conversas, AtendimentoRepositorio atendimentos,
                                                     UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio,
                                                     MensagemRepositorio mensagens, DestinatarioRepositorio destinatarios,
                                                     ConexaoWhatsApp canal, OperadorRepositorio operadores,
                                                     DepartamentoRepositorio departamentos,
                                                     NotificadorDeIntegracao integracoes) {
        return new GerenciarAtendimentoUseCase(conversas, atendimentos, unidadeDeTrabalho, relogio, mensagens,
                destinatarios, canal, operadores, departamentos).comIntegracoes(integracoes);
    }

    @Bean
    ReceberMensagemUseCase receberMensagem(DestinatarioRepositorio destinatarios, ConversaRepositorio conversas,
                                           MensagemRepositorio mensagens, RegistroDeAtendimento atendimentos,
                                           UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio,
                                           AtendimentoAutomatico ura, ConexaoWhatsApp canal,
                                           NotificadorDeIntegracao integracoes) {
        return new ReceberMensagemUseCase(destinatarios, conversas, mensagens, atendimentos, unidadeDeTrabalho, relogio,
                ura, canal).comIntegracoes(integracoes);
    }

    @Bean
    DespacharIntegracoesUseCase despacharIntegracoes(IntegracaoRepositorio integracoes, EnvioDeWebhook webhook, Clock relogio) {
        return new DespacharIntegracoesUseCase(integracoes, webhook, relogio);
    }

    @Bean
    GerenciarIntegracaoUseCase gerenciarIntegracao(IntegracaoRepositorio integracoes, NotificadorDeIntegracao notificador,
                                                   DespacharIntegracoesUseCase despachar, Clock relogio) {
        return new GerenciarIntegracaoUseCase(integracoes, notificador, despachar, relogio);
    }

    @Bean
    RegistrarAuditoriaUseCase registrarAuditoria(AuditoriaRepositorio auditoria, OperadorRepositorio operadores,
                                                 ClienteRepositorio clientes, ConversaRepositorio conversas,
                                                 DestinatarioRepositorio destinatarios, EntregaRepositorio entregas,
                                                 DepartamentoRepositorio departamentos, Clock relogio) {
        return new RegistrarAuditoriaUseCase(auditoria, operadores, clientes, conversas, destinatarios, entregas, departamentos,
                relogio);
    }

    @Bean
    ConsultarAuditoriaUseCase consultarAuditoria(AuditoriaRepositorio auditoria, ClienteRepositorio clientes) {
        return new ConsultarAuditoriaUseCase(auditoria, clientes);
    }

    @Bean
    PainelDoGestorUseCase painelDoGestor(AtendimentoRepositorio atendimentos, ConversaRepositorio conversas,
                                         DestinatarioRepositorio destinatarios, ZoneId fuso) {
        return new PainelDoGestorUseCase(atendimentos, conversas, destinatarios, fuso);
    }

    @Bean
    GuardarArquivoUseCase guardarArquivo(ArquivoRepositorio arquivos, UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new GuardarArquivoUseCase(arquivos, unidadeDeTrabalho, relogio);
    }

    @Bean
    VincularInstanciaUseCase vincularInstancia(InstanciaWhatsAppRepositorio instancias, ClienteRepositorio clientes,
                                               UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new VincularInstanciaUseCase(instancias, clientes, unidadeDeTrabalho, relogio);
    }

    @Bean
    AtendimentoEmEquipeUseCase atendimentoEmEquipe(ConversaRepositorio conversas, ParticipanteRepositorio participantes,
                                                   OperadorRepositorio operadores, DepartamentoRepositorio departamentos,
                                                   MensagemRepositorio mensagens, UnidadeDeTrabalho unidadeDeTrabalho,
                                                   Clock relogio) {
        return new AtendimentoEmEquipeUseCase(conversas, participantes, operadores, departamentos, mensagens,
                unidadeDeTrabalho, relogio);
    }

    @Bean
    AtendimentoAutomatico atendimentoAutomatico(DepartamentoRepositorio departamentos, MensagemRepositorio mensagens,
                                                Protocolos protocolos) {
        return new AtendimentoAutomatico(departamentos, mensagens, protocolos);
    }

    @Bean
    GerenciarDepartamentosUseCase gerenciarDepartamentos(DepartamentoRepositorio departamentos,
                                                         UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new GerenciarDepartamentosUseCase(departamentos, unidadeDeTrabalho, relogio);
    }

    @Bean
    AtualizarStatusPeloCanalUseCase atualizarStatusPeloCanal(MensagemRepositorio mensagens,
                                                             UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new AtualizarStatusPeloCanalUseCase(mensagens, unidadeDeTrabalho, relogio);
    }

    @Bean
    ListarCanaisUseCase listarCanais(ConexaoWhatsApp conexao) {
        return new ListarCanaisUseCase(conexao);
    }

    @Bean
    RelatorioFaturamentoUseCase relatorioFaturamento(ClienteRepositorio clientes, TransacaoRepositorio transacoes,
                                                     MensagemRepositorio mensagens) {
        return new RelatorioFaturamentoUseCase(clientes, transacoes, mensagens);
    }

    @Bean
    RelatorioCampanhasUseCase relatorioCampanhas(CampanhaRepositorio campanhas, MensagemRepositorio mensagens) {
        return new RelatorioCampanhasUseCase(campanhas, mensagens);
    }

    @Bean
    MonitorarFilaUseCase monitorarFila(FilaMensagensEmMemoria fila, MetricasFila metricas,
                                       MensagemRepositorio mensagens, Clock relogio) {
        return new MonitorarFilaUseCase(fila, metricas, mensagens, relogio);
    }

    @Bean
    GerenciarConexaoWhatsAppUseCase gerenciarConexaoWhatsApp(ConexaoWhatsApp conexao) {
        return new GerenciarConexaoWhatsAppUseCase(conexao);
    }

    @Bean
    DispararCampanhaUseCase dispararCampanha(ClienteRepositorio clientes, DestinatarioRepositorio destinatarios,
                                             ConversaRepositorio conversas, MensagemRepositorio mensagens,
                                             TransacaoRepositorio transacoes, CampanhaRepositorio campanhas,
                                             FilaMensagensEmMemoria fila, UnidadeDeTrabalho unidadeDeTrabalho,
                                             Clock relogio, PlanoDoCliente planos, EtiquetasDosContatos etiquetas,
                                             EnvioDeCampanhas envios, LiberacoesDeMensagens liberacoes,
                                             VerificadorDeWhatsApp whatsapp) {
        return new DispararCampanhaUseCase(clientes, destinatarios, conversas, mensagens, transacoes, campanhas, fila,
                unidadeDeTrabalho, relogio, planos, etiquetas, envios, liberacoes).comVerificador(whatsapp);
    }

    @Bean
    LiberarMensagensAgendadasUseCase liberarMensagensAgendadas(LiberacoesDeMensagens liberacoes,
                                                               MensagemRepositorio mensagens,
                                                               FilaMensagensEmMemoria fila,
                                                               UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        return new LiberarMensagensAgendadasUseCase(liberacoes, mensagens, fila, unidadeDeTrabalho, relogio);
    }

    @Bean
    ConsultarHistoricoDoAtendimentoUseCase consultarHistoricoDoAtendimento(AtendimentoRepositorio atendimentos,
                                                                           ConversaRepositorio conversas,
                                                                           DestinatarioRepositorio destinatarios,
                                                                           MensagemRepositorio mensagens) {
        return new ConsultarHistoricoDoAtendimentoUseCase(atendimentos, conversas, destinatarios, mensagens);
    }

    @Bean
    GerenciarDepartamentosDoOperadorUseCase gerenciarDepartamentosDoOperador(DepartamentosDosOperadores vinculos,
                                                                             GerenciarOperadoresUseCase operadores,
                                                                             GerenciarDepartamentosUseCase departamentos,
                                                                             UnidadeDeTrabalho unidadeDeTrabalho) {
        return new GerenciarDepartamentosDoOperadorUseCase(vinculos, operadores, departamentos, unidadeDeTrabalho);
    }

    @Bean
    GarantirDepartamentoGeralUseCase garantirDepartamentoGeral(ClienteRepositorio clientes, DepartamentoRepositorio departamentos,
                                                               ConversaRepositorio conversas,
                                                               UnidadeDeTrabalho unidadeDeTrabalho) {
        return new GarantirDepartamentoGeralUseCase(clientes, departamentos, conversas, unidadeDeTrabalho);
    }

    @Bean
    GerenciarEntregasUseCase gerenciarEntregas(EntregaRepositorio entregas, ConversaRepositorio conversas,
                                               DestinatarioRepositorio destinatarios, MensagemRepositorio mensagens,
                                               ConexaoWhatsApp canal, CatalogoWhatsApp catalogo,
                                               UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio,
                                               NotificadorDeIntegracao integracoes) {
        return new GerenciarEntregasUseCase(entregas, conversas, destinatarios, mensagens, canal, catalogo, unidadeDeTrabalho,
                relogio).comIntegracoes(integracoes);
    }

    @Bean
    GerenciarEtiquetasUseCase gerenciarEtiquetas(EtiquetasDosContatos etiquetas, DestinatarioRepositorio destinatarios,
                                                 UnidadeDeTrabalho unidadeDeTrabalho) {
        return new GerenciarEtiquetasUseCase(etiquetas, destinatarios, unidadeDeTrabalho);
    }

    @Bean
    ConsultarCampanhasUseCase consultarCampanhas(CampanhaRepositorio campanhas, MensagemRepositorio mensagens,
                                                 EnvioDeCampanhas envios) {
        return new ConsultarCampanhasUseCase(campanhas, mensagens, envios);
    }
}
