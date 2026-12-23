package com.example.demo.imovel;

public enum SituacaoLancamento {
    PENDENTE("Pendente"),
    ATRASADO("Atrasado"),
    PAGO("Pago");

    private final String rotulo;

    SituacaoLancamento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
