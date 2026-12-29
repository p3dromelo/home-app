package com.example.demo.imovel;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ComprovanteService {

    private static final Logger LOG = LoggerFactory.getLogger(ComprovanteService.class);
    private static final long TAMANHO_MAXIMO = 10L * 1024 * 1024;

    private final ComprovanteRepository repository;
    private final LancamentoRepository lancamentoRepository;
    private final Path pasta;

    public ComprovanteService(ComprovanteRepository repository,
                              LancamentoRepository lancamentoRepository,
                              @Value("${app.arquivos.dir}") String diretorio) {
        this.repository = repository;
        this.lancamentoRepository = lancamentoRepository;
        this.pasta = Path.of(diretorio, "comprovantes").toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<Comprovante> listar(Long imovelId, Long lancamentoId) {
        buscarLancamento(imovelId, lancamentoId);
        return repository.findByLancamentoIdOrderByCriadoEmAscIdAsc(lancamentoId);
    }

    /** Quantidade de anexos de cada lançamento da lista; quem não tem anexo fica fora do mapa. */
    @Transactional(readOnly = true)
    public Map<Long, Long> contar(List<Lancamento> lancamentos) {
        Map<Long, Long> contagem = new HashMap<>();
        if (lancamentos.isEmpty()) {
            return contagem;
        }
        List<Long> ids = lancamentos.stream().map(Lancamento::getId).toList();
        for (Object[] linha : repository.contarPorLancamento(ids)) {
            contagem.put((Long) linha[0], (Long) linha[1]);
        }
        return contagem;
    }

    @Transactional
    public void anexar(Long imovelId, Long lancamentoId, MultipartFile arquivo, String usuario) {
        Lancamento lancamento = buscarLancamento(imovelId, lancamentoId);
        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException("Escolha um arquivo.");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("O arquivo passa de 10 MB.");
        }
        try {
            FormatoArquivo formato;
            try (InputStream entrada = arquivo.getInputStream()) {
                formato = FormatoArquivo.detectar(entrada.readNBytes(12));
            }
            if (formato == null) {
                throw new IllegalArgumentException("Envie um arquivo PDF, JPG, PNG ou WEBP.");
            }
            // O nome em disco é gerado pelo sistema: o nome enviado nunca vira caminho.
            String nomeArquivo = UUID.randomUUID() + "." + formato.extensao();
            Path destino = pasta.resolve(nomeArquivo);
            Files.createDirectories(pasta);
            apagarSeDesfeito(destino);
            try (InputStream entrada = arquivo.getInputStream()) {
                Files.copy(entrada, destino);
            }
            repository.save(new Comprovante(lancamento, limparNome(arquivo.getOriginalFilename()),
                    nomeArquivo, formato.tipo(), arquivo.getSize(), usuario));
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível gravar o comprovante.", e);
        }
    }

    @Transactional(readOnly = true)
    public Arquivo abrir(Long imovelId, Long lancamentoId, Long comprovanteId) {
        Comprovante c = buscar(imovelId, lancamentoId, comprovanteId);
        Path caminho = pasta.resolve(c.getNomeArquivo());
        if (!Files.isReadable(caminho)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Arquivo não encontrado no servidor.");
        }
        return new Arquivo(c.getNomeOriginal(), c.getTipoConteudo(), caminho);
    }

    @Transactional
    public void excluir(Long imovelId, Long lancamentoId, Long comprovanteId) {
        Comprovante c = buscar(imovelId, lancamentoId, comprovanteId);
        repository.delete(c);
        apagarAposConfirmar(pasta.resolve(c.getNomeArquivo()));
    }

    private Lancamento buscarLancamento(Long imovelId, Long lancamentoId) {
        return lancamentoRepository.findByIdAndImovelId(lancamentoId, imovelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lançamento não encontrado."));
    }

    private Comprovante buscar(Long imovelId, Long lancamentoId, Long comprovanteId) {
        buscarLancamento(imovelId, lancamentoId);
        return repository.findByIdAndLancamentoId(comprovanteId, lancamentoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comprovante não encontrado."));
    }

    private static String limparNome(String nome) {
        if (nome == null) {
            return "comprovante";
        }
        String base = nome.substring(Math.max(nome.lastIndexOf('/'), nome.lastIndexOf('\\')) + 1)
                .replaceAll("\\p{Cntrl}", "")
                .trim();
        if (base.isEmpty()) {
            return "comprovante";
        }
        return base.length() > 200 ? base.substring(base.length() - 200) : base;
    }

    /** Se a transação falhar, o arquivo já gravado é apagado. */
    private static void apagarSeDesfeito(Path caminho) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    apagar(caminho);
                }
            }
        });
    }

    /** O arquivo só sai do disco depois que a exclusão no banco for confirmada. */
    private static void apagarAposConfirmar(Path caminho) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apagar(caminho);
            }
        });
    }

    private static void apagar(Path caminho) {
        try {
            Files.deleteIfExists(caminho);
        } catch (IOException e) {
            LOG.warn("Não foi possível apagar o arquivo {}", caminho, e);
        }
    }

    public record Arquivo(String nome, String tipo, Path caminho) {
    }
}