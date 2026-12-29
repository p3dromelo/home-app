package com.example.demo.imovel;

public enum ModoReajuste {
    VALOR("Novo valor por parcela"),
    PERCENTUAL("Percentual de reajuste");

    private final String rotulo;

    ModoReajuste(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}