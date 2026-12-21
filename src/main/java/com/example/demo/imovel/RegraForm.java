package com.example.demo.imovel;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;

public class RegraForm {

    private Long id;

    @NotNull(message = "Escolha o credor.")
    private Long credorId;

    @NotNull(message = "Escolha o tipo.")
    private TipoPagamento tipo;

    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = "0.00")
    private BigDecimal valor;

    @NotNull(message = "Informe a data.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataInicio;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataFim;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    
    public Long getCredorId() { return credorId; }
    public void setCredorId(Long credorId) { this.credorId = credorId; }

    public TipoPagamento getTipo() { return tipo; }
    public void setTipo(TipoPagamento tipo) { this.tipo = tipo; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
}
