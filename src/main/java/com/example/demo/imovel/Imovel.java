package com.example.demo.imovel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.security.PublicKey;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "imovel")
public class Imovel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 150)
    private String empreendimento;

    @Column(length = 30)
    private String torre;

    private Integer andar;

    @Column(length = 20)
    private String numeroUnidade;

    private LocalDate dataEntregaPrevista;

    @Column(nullable = false)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal valorFinanciado = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal valorFgts = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal percentualObra = BigDecimal.ZERO;

    private BigDecimal taxaJurosObraMensal;

    @Column(nullable = false)
    private boolean possuiTaxaEntrega;

    private BigDecimal valorTaxaEntrega;

    private LocalDate dataTaxaEntrega;

    @Column(length = 1000)
    private String observacoes;

    // Resumo contratual (V3)
    private BigDecimal valorAto;

    private LocalDate dataAto;

    private BigDecimal valorMensal;

    private LocalDate mensaisAte;

    @Column(nullable = false)
    private boolean possuiAnuais;

    private BigDecimal valorAnual;

    private Integer mesAnual;

    @Column(nullable = false)
    private boolean cobraEvolucaoObra;

    //Endereço (V4)
    @Column(length = 8)
    private String cep;

    @Column(length = 150)
    private String logradouro;

    @Column(length = 20)
    private String numeroEndereco;

    @Column(length = 100)
    private String complemento;

    @Column(length = 100)
    private String bairro;

    @Column(length = 100)
    private String cidade;

    @Column(length = 2)
    private String uf;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "imovel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RegraPagamento> regras = new ArrayList<>();

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    public void adicionarRegra(RegraPagamento regra) {
        regra.setImovel(this);
        regras.add(regra);
    }

    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmpreendimento() { return empreendimento; }
    public void setEmpreendimento(String empreendimento) { this.empreendimento = empreendimento; }

    public String getTorre() { return torre; }
    public void setTorre(String torre) { this.torre = torre; }

    public Integer getAndar() { return andar; }
    public void setAndar(Integer andar) { this.andar = andar; }

    public String getNumeroUnidade() { return numeroUnidade; }
    public void setNumeroUnidade(String numeroUnidade) { this.numeroUnidade = numeroUnidade; }

    public LocalDate getDataEntregaPrevista() { return dataEntregaPrevista; }
    public void setDataEntregaPrevista(LocalDate d) { this.dataEntregaPrevista = d; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public BigDecimal getValorFinanciado() { return valorFinanciado; }
    public void setValorFinanciado(BigDecimal v) { this.valorFinanciado = v; }

    public BigDecimal getValorFgts() { return valorFgts; }
    public void setValorFgts(BigDecimal valorFgts) { this.valorFgts = valorFgts; }

    public BigDecimal getPercentualObra() { return percentualObra; }
    public void setPercentualObra(BigDecimal percentualObra) { this.percentualObra = percentualObra; }

    public BigDecimal getTaxaJurosObraMensal() { return taxaJurosObraMensal; }
    public void setTaxaJurosObraMensal(BigDecimal t) { this.taxaJurosObraMensal = t; }

    public boolean isPossuiTaxaEntrega() { return possuiTaxaEntrega; }
    public void setPossuiTaxaEntrega(boolean p) { this.possuiTaxaEntrega = p; }

    public BigDecimal getValorTaxaEntrega() { return valorTaxaEntrega; }
    public void setValorTaxaEntrega(BigDecimal v) { this.valorTaxaEntrega = v; }

    public LocalDate getDataTaxaEntrega() { return dataTaxaEntrega; }
    public void setDataTaxaEntrega(LocalDate d) { this.dataTaxaEntrega = d; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public BigDecimal getValorAto() { return valorAto; }
    public void setValorAto(BigDecimal valorAto) { this.valorAto = valorAto; }

    public LocalDate getDataAto() { return dataAto; }
    public void setDataAto(LocalDate dataAto) { this.dataAto = dataAto; }

    public BigDecimal getValorMensal() { return valorMensal; }
    public void setValorMensal(BigDecimal valorMensal) { this.valorMensal = valorMensal; }

    public LocalDate getMensaisAte() { return mensaisAte; }
    public void setMensaisAte(LocalDate mensaisAte) { this.mensaisAte = mensaisAte; }

    public boolean isPossuiAnuais() { return possuiAnuais; }
    public void setPossuiAnuais(boolean possuiAnuais) { this.possuiAnuais = possuiAnuais; }

    public BigDecimal getValorAnual() { return valorAnual; }
    public void setValorAnual(BigDecimal valorAnual) { this.valorAnual = valorAnual; }

    public Integer getMesAnual() { return mesAnual; }
    public void setMesAnual(Integer mesAnual) { this.mesAnual = mesAnual; }

    public boolean isCobraEvolucaoObra() { return cobraEvolucaoObra; }
    public void setCobraEvolucaoObra(boolean c) { this.cobraEvolucaoObra = c; }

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

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }

    public List<RegraPagamento> getRegras() { return regras; }
}