package com.example.demo.imovel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GrupoRegras {

    private final TipoPagamento tipo;
    private final List<RegraPagamento> regras = new ArrayList<>();

    GrupoRegras(TipoPagamento tipo) {
        this.tipo = tipo;
    }

    void adicionar(RegraPagamento regra) {
        regras.add(regra);
    }

    public TipoPagamento getTipo() { return tipo; }

    public List<RegraPagamento> getRegras() { return regras; }

    public long getParcelas() {
        long soma = 0;
        for (RegraPagamento r : regras) {
            soma += r.getQuantidadeParcelas();
        }
        return soma;
    }

    public BigDecimal getTotal() {
        BigDecimal soma = BigDecimal.ZERO;
        for (RegraPagamento r : regras) {
            if (r.getValorTotal() != null) {
                soma = soma.add(r.getValorTotal());
            }
        }
        return soma;
    }
}