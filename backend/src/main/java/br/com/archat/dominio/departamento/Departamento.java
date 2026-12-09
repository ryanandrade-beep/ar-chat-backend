package br.com.archat.dominio.departamento;

import br.com.archat.dominio.excecao.RegraDeNegocioException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Departamento {
    private final UUID id;
    private final UUID clienteId;
    private String nome;
    private boolean ativo;
    private final Instant criadoEm;
    private final boolean geral;
    private boolean naUra = true;

    public static final String NOME_DO_GERAL = "Geral";

    private Departamento(UUID id, UUID clienteId, String nome, boolean ativo, Instant criadoEm, boolean geral) {
        this.geral = geral;
        this.id = Objects.requireNonNull(id);
        this.clienteId = Objects.requireNonNull(clienteId);
        this.nome = nomeValido(nome);
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm);
    }

    public static Departamento novo(UUID clienteId, String nome, Instant agora) {
        return new Departamento(UUID.randomUUID(), clienteId, nome, true, agora, false);
    }

    public static Departamento novoGeral(UUID clienteId, Instant agora) {
        return new Departamento(UUID.randomUUID(), clienteId, NOME_DO_GERAL, true, agora, true);
    }

    public static Departamento reconstituir(UUID id, UUID clienteId, String nome, boolean ativo, Instant criadoEm) {
        return new Departamento(id, clienteId, nome, ativo, criadoEm, false);
    }

    public static Departamento reconstituir(UUID id, UUID clienteId, String nome, boolean ativo, Instant criadoEm,
                                            boolean geral) {
        return new Departamento(id, clienteId, nome, ativo, criadoEm, geral);
    }

    private static String nomeValido(String nome) {
        if (nome == null || nome.isBlank() || nome.strip().length() > 60) {
            throw new RegraDeNegocioException("Informe o nome do departamento (até 60 caracteres)");
        }
        return nome.strip();
    }

    public static Departamento reconstituir(UUID id, UUID clienteId, String nome, boolean ativo, Instant criadoEm,
                                            boolean geral, boolean naUra) {
        Departamento d = new Departamento(id, clienteId, nome, ativo, criadoEm, geral);
        d.naUra = naUra;
        return d;
    }

    public void alterar(String nome, boolean ativo) {
        alterar(nome, ativo, naUra);
    }

    public void alterar(String nome, boolean ativo, boolean naUra) {
        if (geral) {
            throw new RegraDeNegocioException("O departamento Geral é o padrão e não pode ser editado nem desativado");
        }
        this.nome = nomeValido(nome);
        this.ativo = ativo;
        this.naUra = naUra;
    }

    public boolean pertenceA(UUID clienteId) {
        return this.clienteId.equals(clienteId);
    }

    public UUID id() { return id; }
    public UUID clienteId() { return clienteId; }
    public String nome() { return nome; }
    public boolean ativo() { return ativo; }
    public Instant criadoEm() { return criadoEm; }
    public boolean geral() { return geral; }
    public boolean naUra() { return naUra; }
    public boolean noMenuDaUra() { return ativo && naUra && !geral; }
}
