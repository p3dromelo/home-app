package com.example.demo.imovel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrevisaoGeracao {
    
    private final List<Linha> linhas = new ArrayList<>();

    void adicionar(Linha linha) {
        linhas.add(linha);
    }

    public List<Linha> getLinhas() { return linhas; }

    public int getTotalACriar() {
        int soma = 0;
        for (Linha l : linhas) {
            soma += l.getACriar();
        }
        return soma;
    }

    public int getTotalExistentes() {
        int soma = 0;
        for (Linha l : linhas) {
            soma += l.getExistentes();
        }
        return soma;
    }

    public BigDecimal getValorACriar() {
        BigDecimal soma = BigDecimal.ZERO;
        for (Linha l : linhas) {
            soma = soma.add(l.getValorACriar());
        }
        return soma;
    }

    public static class Linha {

        private final RegraPagamento regra;
        private final LocalDate primeiro;
        private final LocalDate ultimo;
        private final int aCriar;
        private final int existentes;
        private final BigDecimal valorACriar;

        Linha(RegraPagamento regra, LocalDate primeiro, LocalDate ultimo, int aCriar, int existentes, BigDecimal valorACriar) {
            this.regra = regra;
            this.primeiro = primeiro;
            this.ultimo = ultimo;
            this.aCriar = aCriar;
            this.existentes = existentes;
            this.valorACriar = valorACriar;
        }

        public RegraPagamento getRegra() { return regra; }
        public LocalDate getPrimeiro() { return primeiro; }
        public LocalDate getUltimo() { return ultimo; }
        public int getACriar() { return aCriar; }
        public int getExistentes() { return existentes; }
        public BigDecimal getValorACriar() { return valorACriar; } 
    }
}
