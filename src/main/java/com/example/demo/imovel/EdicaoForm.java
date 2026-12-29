package com.example.demo.imovel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;

public class EdicaoForm {

    @NotNull(message = "Informe o valor.")
    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = "0.00")
    private BigDecimal valor;

    @NotNull(message = "Informe o vencimento.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate vencimento;

    @NotBlank(message = "Informe o motivo da alteração.")
    @Size(max = 200, message = "Use no máximo 200 caracteres.")
    private String motivo;

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; } 

    public LocalDate getVencimento() { return vencimento; }
    public void setVencimento(LocalDate vencimento) { this.vencimento = vencimento; }
    
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
   
}
