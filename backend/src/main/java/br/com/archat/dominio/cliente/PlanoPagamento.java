package br.com.archat.dominio.cliente;

import java.math.BigDecimal;

interface PlanoPagamento {
    BigDecimal disponivel(Cliente cliente);

    void cobrar(Cliente cliente, BigDecimal valor);

    void estornar(Cliente cliente, BigDecimal valor);
}
