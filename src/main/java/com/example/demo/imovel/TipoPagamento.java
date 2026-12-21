package com.example.demo.imovel;

public enum TipoPagamento {
    ATO("Ato"),
    MENSAL("Mensal"),
    ANUAL("Anual");

    private final String rotulo;

    TipoPagamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}