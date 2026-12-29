package com.example.demo.imovel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Conferencia {

    private final List<Item> itens = new ArrayList<>();
    private BigDecimal totalAto = BigDecimal.ZERO;
    private BigDecimal totalMensal = BigDecimal.ZERO;
    private BigDecimal totalAnual = BigDecimal.ZERO;

    void adicionar(Item item) { itens.add(item); }
    void somarAto(BigDecimal v) { totalAto = totalAto.add(v); }
    void somarMensal(BigDecimal v) { totalMensal = totalMensal.add(v); }
    void somarAnual(BigDecimal v) { totalAnual = totalAnual.add(v); }

    public List<Item> getItens() { return itens; }
    public BigDecimal getTotalAto() { return totalAto; }
    public BigDecimal getTotalMensal() { return totalMensal; }
    public BigDecimal getTotalAnual() { return totalAnual; }

    public BigDecimal getTotalGeral() {
        return totalAto.add(totalMensal).add(totalAnual);
    }

    /** Quantos itens não conferem com o cadastro (falta, excesso ou sem valor no cadastro). */
    public long getDivergencias() {
        return itens.stream()
                .filter(i -> !"OK".equals(i.getSituacao()) && !"VAZIO".equals(i.getSituacao()))
                .count();
    }

    public static class Item {

        private final String rotulo;
        private final String detalhe;
        private final BigDecimal esperado;
        private final BigDecimal encontrado;
        private final String situacao;

        Item(String rotulo, BigDecimal esperado, BigDecimal encontrado, String situacao) {
            this(rotulo, null, esperado, encontrado, situacao);
        }

        Item(String rotulo, String detalhe, BigDecimal esperado, BigDecimal encontrado, String situacao) {
            this.rotulo = rotulo;
            this.detalhe = detalhe;
            this.esperado = esperado;
            this.encontrado = encontrado;
            this.situacao = situacao;
        }

        public String getRotulo() { return rotulo; }
        public String getDetalhe() { return detalhe; }
        public BigDecimal getEsperado() { return esperado; }
        public BigDecimal getEncontrado() { return encontrado; }
        public String getSituacao() { return situacao; }

        /** Valor absoluto da diferença entre as regras e o cadastro. */
        public BigDecimal getDiferencaAbsoluta() {
            return esperado == null ? encontrado : encontrado.subtract(esperado).abs();
        }
    }
}