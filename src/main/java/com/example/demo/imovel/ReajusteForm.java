package com.example.demo.imovel;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;

public class ReajusteForm {

    @NotNull(message = "Escolha o credor.")
    private Long credorId;

    @NotNull(message = "Escolha o tipo.")
    private TipoPagamento tipo = TipoPagamento.MENSAL;

    @NotNull(message = "Informe a data.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @NotNull
    private ModoReajuste modo = ModoReajuste.VALOR;

    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = "0.00")
    private BigDecimal valor;

    @DecimalMin(value = "-99.99", message = "O percentual não pode zerar o valor.")
    @NumberFormat(pattern = "0.####")
    private BigDecimal percentual;

    @NotBlank(message = "Informe o motivo do reajuste.")
    @Size(max = 200, message = "Use no máximo 200 caracteres.")
    private String motivo;

    /** Identifica a prévia mostrada; se algum campo mudar, a confirmação pede nova prévia. */
    public String gerarAssinatura() {
        BigDecimal numero = modo == ModoReajuste.VALOR ? valor : percentual;
        return credorId + "|" + tipo + "|" + desde + "|" + modo + "|"
                + (numero == null ? "" : numero.stripTrailingZeros().toPlainString());
    }

    public Long getCredorId() { return credorId; }
    public void setCredorId(Long credorId) { this.credorId = credorId; }

    public TipoPagamento getTipo() { return tipo; }
    public void setTipo(TipoPagamento tipo) { this.tipo = tipo; }

    public LocalDate getDesde() { return desde; }
    public void setDesde(LocalDate desde) { this.desde = desde; }

    public ModoReajuste getModo() { return modo; }
    public void setModo(ModoReajuste modo) { this.modo = modo; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public BigDecimal getPercentual() { return percentual; }
    public void setPercentual(BigDecimal percentual) { this.percentual = percentual; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}