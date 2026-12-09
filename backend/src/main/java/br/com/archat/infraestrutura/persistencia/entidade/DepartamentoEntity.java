package br.com.archat.infraestrutura.persistencia.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "departamento")
public class DepartamentoEntity {
    @Id
    private UUID id;
    @Column(name = "cliente_id")
    private UUID clienteId;
    private String nome;
    private boolean ativo;
    @Column(name = "criado_em")
    private Instant criadoEm;
    private boolean geral;
    @Column(name = "na_ura")
    private boolean naUra = true;

    protected DepartamentoEntity() {
    }

    public DepartamentoEntity(UUID id, UUID clienteId, String nome, boolean ativo, Instant criadoEm, boolean geral) {
        this.geral = geral;
        this.id = id;
        this.clienteId = clienteId;
        this.nome = nome;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
    }

    public DepartamentoEntity(UUID id, UUID clienteId, String nome, boolean ativo, Instant criadoEm, boolean geral,
                              boolean naUra) {
        this(id, clienteId, nome, ativo, criadoEm, geral);
        this.naUra = naUra;
    }

    public UUID getId() { return id; }
    public UUID getClienteId() { return clienteId; }
    public String getNome() { return nome; }
    public boolean isAtivo() { return ativo; }
    public Instant getCriadoEm() { return criadoEm; }
    public boolean isGeral() { return geral; }
    public boolean isNaUra() { return naUra; }
}
