package br.com.archat.apresentacao.controlador;

import br.com.archat.aplicacao.monitoramento.MonitorarFilaUseCase;
import br.com.archat.apresentacao.dto.RelatorioDtos.QueueStatus;
import br.com.archat.apresentacao.seguranca.AdministradorAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/queue")
@Tag(name = "Monitoramento da fila")
class FilaController {
    private final MonitorarFilaUseCase monitorar;
    @org.springframework.beans.factory.annotation.Autowired
    private br.com.archat.aplicacao.porta.UltimosEnvios ultimosEnvios;

    FilaController(MonitorarFilaUseCase monitorar) {
        this.monitorar = monitorar;
    }

    @GetMapping("/status")
    @Operation(summary = "Situação da fila agora: pendentes por prioridade, enviadas, falhas e espera média (admin)")
    QueueStatus status(AdministradorAutenticado administrador) {
        return QueueStatus.de(monitorar.emitir());
    }

    @GetMapping("/recent")
    @Operation(summary = "Últimas mensagens que passaram pela fila, de todas as empresas: origem, prioridade, status, "
            + "tentativas, custo e id no WhatsApp (admin)")
    java.util.List<br.com.archat.aplicacao.porta.UltimosEnvios.Envio> recentes(AdministradorAutenticado administrador,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "30") int limit) {
        return ultimosEnvios.listar(Math.max(1, Math.min(limit, 100)));
    }
}
