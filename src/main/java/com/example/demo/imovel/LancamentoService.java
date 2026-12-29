package com.example.demo.imovel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LancamentoService {

    private final ImovelRepository imovelRepository;
    private final RegraPagamentoRepository regraRepository;
    private final LancamentoRepository lancamentoRepository;

    public LancamentoService(ImovelRepository imovelRepository,
                             RegraPagamentoRepository regraRepository,
                             LancamentoRepository lancamentoRepository) {
        this.imovelRepository = imovelRepository;
        this.regraRepository = regraRepository;
        this.lancamentoRepository = lancamentoRepository;
    }

    @Transactional(readOnly = true)
    public Imovel buscarImovel(Long id) {
        return imovelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imóvel não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Lancamento> listar(Long imovelId) {
        return lancamentoRepository.findByImovelIdOrderByDataVencimentoAscIdAsc(imovelId);
    }

    public List<Lancamento> filtrar(List<Lancamento> todos, SituacaoLancamento situacao) {
        if (situacao == null) {
            return todos;
        }
        List<Lancamento> filtrados = new ArrayList<>();
        for (Lancamento l : todos) {
            if (l.getSituacao() == situacao) {
                filtrados.add(l);
            }
        }
        return filtrados;
    }

    public ResumoLancamentos resumir(List<Lancamento> lancamentos) {
        ResumoLancamentos resumo = new ResumoLancamentos();
        for (Lancamento l : lancamentos) {
            resumo.somar(l);
        }
        return resumo;
    }

    /** Mostra o que seria criado, sem gravar nada. */
    @Transactional(readOnly = true)
    public PrevisaoGeracao prever(Long imovelId) {
        Set<String> existentes = chavesExistentes(imovelId);
        PrevisaoGeracao previsao = new PrevisaoGeracao();
        for (RegraPagamento r : regrasOrdenadas(imovelId)) {
            List<LocalDate> datas = vencimentos(r);
            if (datas.isEmpty()) {
                continue;
            }
            int jaExistem = 0;
            int aCriar = 0;
            for (LocalDate d : datas) {
                if (existentes.contains(chave(r.getId(), d))) {
                    jaExistem++;
                } else {
                    aCriar++;
                }
            }
            BigDecimal valor = r.getValor().multiply(BigDecimal.valueOf(aCriar));
            previsao.adicionar(new PrevisaoGeracao.Linha(
                    r, datas.get(0), datas.get(datas.size() -1), aCriar, jaExistem, valor));
        }
        return previsao;
    }

    /** Cria só as parcelas que ainda não existemç as existentes (pagas ou editadas) não são tocadas. */
    @Transactional
    public int gerar(Long imovelId) {
        Imovel imovel = imovelRepository.findById(imovelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imóvel não encontrado."));
        Set<String> chaves = chavesExistentes(imovelId);
        int criados = 0;
        for (RegraPagamento r : regrasOrdenadas(imovelId)) {
            for (LocalDate vencimento : vencimentos(r)) {
                if (chaves.add(chave(r.getId(), vencimento))) {
                    Lancamento l = new Lancamento();
                    l.setImovel(imovel);
                    l.setRegra(r);
                    l.setCredor(r.getCredor());
                    l.setTipo(r.getTipo());
                    l.setCompetencia(vencimento.withDayOfMonth(1));
                    l.setDataVencimento(vencimento);
                    l.setDataOriginal(vencimento);
                    l.setValorPrevisto(r.getValor());
                    lancamentoRepository.save(l);
                    criados++;
                }
            }
        }
        return criados;
    }

    @Transactional(readOnly = true)
    public Lancamento buscarLancamento(Long imovelId, Long lancamentoId) {
        return buscar(imovelId, lancamentoId);
    }

    @Transactional
    public void registrarPagamento(Long imovelId, Long lancamentoId, PagamentoForm f) {
        Lancamento l = buscar(imovelId, lancamentoId);
        l.setPago(true);
        l.setDataPagamento(f.getDataPagamento());
        l.setValorPago(f.getValorPago() != null ? f.getValorPago() : l.getValorPrevisto());
        String obs = f.getObservacao();
        l.setObservacao(obs == null || obs.isBlank() ? null : obs.trim());
    }

    @Transactional
    public void desfazerPagamento(Long imovelId, Long lancamentoId) {
        Lancamento l = buscar(imovelId, lancamentoId);
        l.setPago(false);
        l.setDataPagamento(null);
        l.setValorPago(null);
    }

    /** Datas de vencimento que a regra gera: ato (1), mensal (a cada mês) ou anual (a cada 12 meses). */
    static List<LocalDate> vencimentos(RegraPagamento r) {
        List<LocalDate> datas = new ArrayList<>();
        LocalDate inicio = r.getDataInicio();
        if (r.getTipo() == TipoPagamento.ATO || r.getDataFim() == null) {
            datas.add(inicio);
            return datas;
        }
        int dia = inicio.getDayOfMonth();
        int passo = r.getTipo() == TipoPagamento.ANUAL ? 12 : 1;
        YearMonth atual = YearMonth.from(inicio);
        YearMonth ultimo = YearMonth.from(r.getDataFim());
        while (!atual.isAfter(ultimo)) {
            datas.add(atual.atDay(Math.min(dia, atual.lengthOfMonth())));
            atual = atual.plusMonths(passo);
        }
        return datas;
    }

    private List<RegraPagamento> regrasOrdenadas(Long imovelId) {
        List<RegraPagamento> regras = new ArrayList<>(regraRepository.findByImovelId(imovelId));
        regras.sort(Comparator.comparing((RegraPagamento r) -> r.getTipo().ordinal())
                .thenComparing(r -> r.getCredor().getNome())
                .thenComparing(RegraPagamento::getDataInicio));
        return regras;
    }

    private Set<String> chavesExistentes(Long imovelId) {
        Set<String> chaves = new HashSet<>();
        for (Lancamento l : lancamentoRepository.findByImovelIdOrderByDataVencimentoAscIdAsc(imovelId)) {
            if (l.getRegra() != null) {
                chaves.add(chave(l.getRegra().getId(), l.getDataOriginal()));
            }
        }
        return chaves;
    }

    private static String chave(Long regraId, LocalDate vencimento) {
        return regraId + "|" + vencimento;
    }

    private Lancamento buscar(Long imovelId, Long lancamentoId) {
        return lancamentoRepository.findByIdAndImovelId(lancamentoId, imovelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lançamento não encontrado."));
    }
}
