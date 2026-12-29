package com.example.demo.imovel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Registro imutável de uma alteração de valor ou vencimento. */
@Entity
@Table(name = "lancamento_alteracao")
public class LancamentoAlteracao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lancamento_id")
    private Lancamento lancamento;

    @Column(name = "valor_anterior", nullable = false)
    private BigDecimal valorAnterior;

    @Column(name = "valor_novo", nullable = false)
    private BigDecimal valorNovo;

    @Column(name = "vencimento_anterior", nullable = false)
    private LocalDate vencimentoAnterior;

    @Column(name = "vencimento_novo", nullable = false)
    private LocalDate vencimentoNovo;

    @Column(nullable = false, length = 200)
    private String motivo;

    @Column(nullable = false, length = 150)
    private String usuario;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected LancamentoAlteracao() {
    }

    public LancamentoAlteracao(Lancamento lancamento, BigDecimal valorNovo, LocalDate vencimentoNovo,
                               String motivo, String usuario) {
        this.lancamento = lancamento;
        this.valorAnterior = lancamento.getValorPrevisto();
        this.valorNovo = valorNovo;
        this.vencimentoAnterior = lancamento.getDataVencimento();
        this.vencimentoNovo = vencimentoNovo;
        this.motivo = motivo.trim();
        this.usuario = usuario;
        this.criadoEm = LocalDateTime.now(Lancamento.ZONA);
    }

    public BigDecimal getValorAnterior() { return valorAnterior; }
    public BigDecimal getValorNovo() { return valorNovo; }
    public LocalDate getVencimentoAnterior() { return vencimentoAnterior; }
    public LocalDate getVencimentoNovo() { return vencimentoNovo; }
    public String getMotivo() { return motivo; }
    public String getUsuario() { return usuario; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}