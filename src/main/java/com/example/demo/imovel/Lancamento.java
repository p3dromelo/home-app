package com.example.demo.imovel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Locale;

@Entity
@Table(name = "lancamento")
public class Lancamento {
    
    public static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "imovel_id")
    private Imovel imovel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regra_id")
    private RegraPagamento regra;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "credor_id")
    private Credor credor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoPagamento tipo;

    @Column(nullable = false)
    private LocalDate competencia;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @Column(name = "data_original", nullable = false)
    private LocalDate dataOriginal;

    @Column(name = "valor_previsto", nullable = false)
    private BigDecimal valorPrevisto;

    @Column(nullable = false)
    private boolean pago;

    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;

    @Column(name = "valor_pago")
    private BigDecimal valorPago;

    @Column(length = 500)
    private String observacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now(ZONA);
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = LocalDateTime.now(ZONA);
    }

    /** Ex.: "Mensal Novembro/26 - Construtora", "Anual 2026 - Webropay", "Ato - Construtora". */
    public String getDescricao() {
        String nomeCredor = credor == null ? "" : credor.getNome();
        String base;
        if (tipo == TipoPagamento.MENSAL) {
            Locale pt = Locale.forLanguageTag("pt-BR");
            String mes = competencia.getMonth().getDisplayName(TextStyle.FULL, pt);
            base = "Mensal " + mes.substring(0,1).toUpperCase(pt) + mes.substring(1)
                    + "/" + String.format("%02d", competencia.getYear() % 100);
        } else if (tipo == TipoPagamento.ANUAL) {
            base = "Anual " + competencia.getYear();
        } else {
            base = "Ato";
        }
        return base + " - " + nomeCredor;
    }

    public SituacaoLancamento getSituacao() {
        if (pago) {
            return SituacaoLancamento.PAGO;
        }
        return dataVencimento.isBefore(LocalDate.now(ZONA))
                ? SituacaoLancamento.ATRASADO
                : SituacaoLancamento.PENDENTE;
    }

    /** O que foi pago, se já pago; senão, o valor previsto. */
    public BigDecimal getValorEfetivo() {
        return pago && valorPago != null ? valorPago : valorPrevisto;
    }

    public Long getId() { return id; }

    public Imovel getImovel() { return imovel; }
    public void setImovel(Imovel imovel) { this.imovel = imovel; } 

    public RegraPagamento getRegra() { return regra; }
    public void setRegra(RegraPagamento regra) { this.regra = regra; }

    public Credor getCredor() { return credor; }
    public void setCredor(Credor credor) { this.credor = credor; }

    public TipoPagamento getTipo() { return tipo; }
    public void setTipo(TipoPagamento tipo) { this.tipo = tipo; }

    public LocalDate getCompetencia() { return competencia; }
    public void setCompetencia(LocalDate competencia) { this.competencia = competencia; }

    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }

    public LocalDate getDataOriginal() { return dataOriginal; }
    public void setDataOriginal(LocalDate dataOriginal) { this.dataOriginal = dataOriginal; }

    public BigDecimal getValorPrevisto() { return valorPrevisto; }
    public void setValorPrevisto(BigDecimal valorPrevisto) { this.valorPrevisto = valorPrevisto; }

    public boolean isPago() { return pago; }
    public void setPago(boolean pago) { this.pago = pago; }

    public LocalDate getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDate dataPagamento) { this.dataPagamento = dataPagamento; }

    public BigDecimal getValorPago() { return valorPago; }
    public void setValorPago(BigDecimal valorPago) { this.valorPago = valorPago; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) {this.observacao = observacao; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
