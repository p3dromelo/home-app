package com.example.demo.imovel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "regra_pagamento")
public class RegraPagamento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "imovel_id")
    private Imovel imovel;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "credor_id")
    private Credor credor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoPagamento tipo;

     @Column(nullable = false)
    private BigDecimal valor;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;
    
    @Column(name = "data_fim")
    private LocalDate dataFim;

    public Long getId() { return id; }

    public Imovel getImovel() { return imovel; }
    public void setImovel(Imovel imovel) { this.imovel = imovel; }

    public Credor getCredor() { return credor; }
    public void setCredor(Credor credor) { this.credor = credor; }

    public TipoPagamento getTipo() { return tipo; }
    public void setTipo(TipoPagamento tipo) { this.tipo = tipo; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public long getQuantidadeParcelas() {
        if (dataInicio == null) {
            return 0;
        }
        if (tipo == TipoPagamento.ATO || dataFim == null) {
            return 1;
        }
        long meses = ChronoUnit.MONTHS.between(YearMonth.from(dataInicio), YearMonth.from(dataFim));
        if (meses < 0) {
            return 0;
        }
        return tipo == TipoPagamento.ANUAL ? meses / 12 + 1 : meses + 1;
    }

    public BigDecimal getValorTotal() {
        return valor == null ? null : valor.multiply(BigDecimal.valueOf(getQuantidadeParcelas()));
    }

}
