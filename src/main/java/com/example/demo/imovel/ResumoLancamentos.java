package com.example.demo.imovel;

import java.math.BigDecimal;

public class ResumoLancamentos {

    private BigDecimal pago = BigDecimal.ZERO;
    private BigDecimal pendente = BigDecimal.ZERO;
    private BigDecimal atrasado = BigDecimal.ZERO;
    private int qtdPago;
    private int qtdPendente;
    private int qtdAtrasado;

    void somar(Lancamento l) {
        switch (l.getSituacao()) {
            case PAGO -> {
                pago = pago.add(l.getValorEfetivo());
                qtdPago++;
            }
            case ATRASADO -> {
                atrasado = atrasado.add(l.getValorPrevisto());
                qtdAtrasado++;
            }
            case PENDENTE -> {
                pendente = pendente.add(l.getValorPrevisto());
                qtdPendente++;
            }
        }
    }

    public BigDecimal getPago() { return pago; }
    public BigDecimal getPendente() { return pendente; }
    public BigDecimal getAtrasado() { return atrasado; }
    public int getQtdPago() { return qtdPago; }
    public int getQtdPendente() { return qtdPendente; }
    public int getQtdAtrasado() { return qtdAtrasado; }

    /** O que ainda falta pagar (pendente + atrasado). */
    public BigDecimal getEmAberto() { return pendente.add(atrasado); }

    public int getQuantidade() { return qtdPago + qtdPendente + qtdAtrasado; }
}