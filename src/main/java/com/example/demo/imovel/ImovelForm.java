package com.example.demo.imovel;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;

public class ImovelForm {

    /** Sem separador de milhar: "1.234,56" vira erro em vez de ser lido como 123456. */
    private  static final String MOEDA = "0.00";

    private Long id;

    @NotBlank(message = "Informe o nome do imóvel")
    @Size(max = 120, message = "Use no máximo 120 caracteres.")
    private String nome;

    @Min(value = 0, message = "O andar não pode ser negativo.")
    @Max(value = 120, message = "Informe uma andar válido.")
    private Integer andar;

    @Size(max = 20, message = "Use no máximo 20 caracteres.")
    private String numeroUnidade;

    @NotNull(message = "Informe o valor total.")
    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = MOEDA)
    private BigDecimal valorTotal;

    @NotNull(message = "Informe o valor financiado (use 0,00 se não houver).")
    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = MOEDA)
    private BigDecimal valorFinanciado;

    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = MOEDA)
    private BigDecimal valorAto;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataAto;

    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = MOEDA)
    private BigDecimal valorMensal;

    /** Formato do campo mês do navegador: aaaa-mm (ex.: 2028-08) */
    private  String mensaisAte;

    private boolean possuiAnuais;

    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = MOEDA)
    private BigDecimal valorAnual;

    @Min(value = 1, message = "Escolha o mês.")
    @Max(value = 12, message = "Escolha o mês.")
    private Integer mesAnual;

    private boolean possuiTaxaEntrega;

    @PositiveOrZero(message = "O valor não pode ser negativo.")
    @NumberFormat(pattern = MOEDA)
    private BigDecimal valorTaxaEntrega;

    private boolean cobraEvolucaoObra;

    @Pattern(regexp = "^$|^\\d{5}-?\\d{3}$", message = "Informe um CEP válido, como 01001-000.")
    private String cep;

    @Size(max = 150, message = "Use no máximo 150 caracteres.")
    private String logradouro;

    @Size(max = 20, message = "Use no máximo 20 caracteres.")
    private String numeroEndereco;

    @Size(max = 100, message = "Use no máximo 100 caracteres.")
    private String complemento;

    @Size(max = 100, message = "Use no máximo 100 caracteres.")
    private String bairro;

    @Size(max = 100, message = "Use no máximo 100 caracteres.")
    private String cidade;

    @Pattern(regexp = "^$|^[A-Za-z]{2}$", message = "Use a sigla do estado, com 2 letras.")
    private String uf;

    public Long getId() { return  id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getAndar() { return andar; }
    public void setAndar(Integer andar) { this.andar = andar; }

    public String getNumeroUnidade() { return numeroUnidade; }
    public void setNumeroUnidade(String numeroUnidade) { this.numeroUnidade = numeroUnidade; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public BigDecimal getValorFinanciado() { return valorFinanciado; }
    public void setValorFinanciado(BigDecimal valorFinanciado) { this.valorFinanciado = valorFinanciado; }

    public BigDecimal getValorAto() { return valorAto; }
    public void setValorAto(BigDecimal valorAto) { this.valorAto = valorAto; }

    public LocalDate getDataAto() { return dataAto; }
    public void setDataAto(LocalDate dataAto) { this.dataAto = dataAto; }

    public BigDecimal getValorMensal() { return valorMensal; }
    public void setValorMensal(BigDecimal valorMensal) { this.valorMensal = valorMensal; }

    public String getMensaisAte() { return mensaisAte; }
    public void setMensaisAte(String mensaisAte) { this.mensaisAte = mensaisAte; }

    public boolean isPossuiAnuais() { return possuiAnuais; }
    public void setPossuiAnuais(boolean possuiAnuais) { this.possuiAnuais = possuiAnuais; }

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }

    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }

    public String getNumeroEndereco() { return numeroEndereco; }
    public void setNumeroEndereco(String numeroEndereco) { this.numeroEndereco = numeroEndereco; }

    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }


    public BigDecimal getValorAnual() { return valorAnual; }
    public void setValorAnual(BigDecimal valorAnual) { this.valorAnual = valorAnual; }

    public Integer getMesAnual() { return mesAnual; }
    public void setMesAnual(Integer mesAnual) { this.mesAnual = mesAnual; }

    public boolean isPossuiTaxaEntrega() { return possuiTaxaEntrega; }
    public void setPossuiTaxaEntrega(boolean possuiTaxaEntrega) { this.possuiTaxaEntrega = possuiTaxaEntrega; }

    public BigDecimal getValorTaxaEntrega() { return valorTaxaEntrega; }
    public void setValorTaxaEntrega(BigDecimal valorTaxaEntrega) { this.valorTaxaEntrega = valorTaxaEntrega; }

    public boolean isCobraEvolucaoObra() { return cobraEvolucaoObra; }
    public void setCobraEvolucaoObra(boolean cobraEvolucaoObra) { this.cobraEvolucaoObra = cobraEvolucaoObra; }
}
