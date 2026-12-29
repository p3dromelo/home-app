package com.example.demo.imovel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** O que um reajuste em lote faria, antes de gravar. */
public class PreviaReajuste {

    private static final int LIMITE_NA_TELA = 10;

    private final List<Linha> linhas = new ArrayList<>();

    void adicionar(Lancamento lancamento, BigDecimal valorNovo) {
        linhas.add(new Linha(lancamento, valorNovo));
    }

    public int getQuantidade() { return linhas.size(); }

    public List<Linha> getPrimeiras() {
        return linhas.subList(0, Math.min(LIMITE_NA_TELA, linhas.size()));
    }

    public int getRestantes() { return Math.max(0, linhas.size() - LIMITE_NA_TELA); }

    public BigDecimal getTotalAtual() {
        BigDecimal soma = BigDecimal.ZERO;
        for (Linha l : linhas) {
            soma = soma.add(l.getLancamento().getValorPrevisto());
        }
        return soma;
    }

    public BigDecimal getTotalNovo() {
        BigDecimal soma = BigDecimal.ZERO;
        for (Linha l : linhas) {
            soma = soma.add(l.getValorNovo());
        }
        return soma;
    }

    public BigDecimal getDiferenca() { return getTotalNovo().subtract(getTotalAtual()); }

    public static class Linha {

        private final Lancamento lancamento;
        private final BigDecimal valorNovo;

        Linha(Lancamento lancamento, BigDecimal valorNovo) {
            this.lancamento = lancamento;
            this.valorNovo = valorNovo;
        }

        public Lancamento getLancamento() { return lancamento; }
        public BigDecimal getValorNovo() { return valorNovo; }
    }
}