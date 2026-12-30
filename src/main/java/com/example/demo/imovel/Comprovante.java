package com.example.demo.imovel;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "comprovante")
public class Comprovante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lancamento_id")
    private Lancamento lancamento;

    @Column(name = "nome_original", nullable = false, length = 200)
    private String nomeOriginal;

    @Column(name = "nome_arquivo", nullable = false, unique = true, length = 60)
    private String nomeArquivo;

    @Column(name = "tipo_conteudo", nullable = false, length = 50)
    private String tipoConteudo;

    @Column(nullable = false)
    private long tamanho;

    @Column(nullable = false, length = 150)
    private String usuario;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected Comprovante() {
    }

    public Comprovante(Lancamento lancamento, String nomeOriginal, String nomeArquivo,
                       String tipoConteudo, long tamanho, String usuario) {
        this.lancamento = lancamento;
        this.nomeOriginal = nomeOriginal;
        this.nomeArquivo = nomeArquivo;
        this.tipoConteudo = tipoConteudo;
        this.tamanho = tamanho;
        this.usuario = usuario;
        this.criadoEm = LocalDateTime.now(Lancamento.ZONA);
    }
    
    public Long getId() { return id; }
    public String getNomeOriginal() { return nomeOriginal; }
    public String getNomeArquivo() { return nomeArquivo; }
    public String getTipoConteudo() { return tipoConteudo; }
    public String getUsuario() { return usuario; }
    public LocalDateTime getCriadoEm() { return criadoEm; }

    public String getTamanhoFormatado() {
        if (tamanho < 1024 * 1024) {
            return Math.max(1, tamanho / 1024) + " KB";
        }
        return String.format(Locale.forLanguageTag("pt-BR"), "%.1f MB",tamanho / (1024.0 * 1024.0));
    }
}