package com.example.demo.imovel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FinanceiroService {

    private static final BigDecimal TOLERANCIA_MEDIA = new BigDecimal("0.01");

    private final ImovelRepository imovelRepository;
    private final RegraPagamentoRepository regraRepository;
    private final CredorRepository credorRepository;

    public FinanceiroService(ImovelRepository imovelRepository,
                             RegraPagamentoRepository regraRepository,
                             CredorRepository credorRepository) {
        this.imovelRepository = imovelRepository;
        this.regraRepository = regraRepository;
        this.credorRepository = credorRepository;
    }

    @Transactional(readOnly = true)
    public Imovel buscarImovel(Long id) {
        return imovelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imóvel não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<RegraPagamento> listarRegras(Long imovelId) {
        List<RegraPagamento> regras = new ArrayList<>(regraRepository.findByImovelId(imovelId));
        regras.sort(Comparator.comparing((RegraPagamento r) -> r.getTipo().ordinal())
                .thenComparing(r -> r.getCredor().getNome())
                .thenComparing(RegraPagamento::getDataInicio));
        return regras;
    }

    @Transactional(readOnly = true)
    public List<Credor> listarCredores() {
        return credorRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public RegraForm carregarRegra(Long imovelId, Long regraId) {
        RegraPagamento r = buscarRegra(imovelId, regraId);
        RegraForm f = new RegraForm();
        f.setId(r.getId());
        f.setCredorId(r.getCredor().getId());
        f.setTipo(r.getTipo());
        f.setValor(r.getValor());
        f.setDataInicio(r.getDataInicio());
        f.setDataFim(r.getDataFim());
        return f;
    }

    @Transactional
    public void salvarRegra(Long imovelId, RegraForm f) {
        Imovel imovel = buscarImovel(imovelId);
        RegraPagamento r = f.getId() == null ? new RegraPagamento() : buscarRegra(imovelId, f.getId());
        Credor credor = credorRepository.findById(f.getCredorId())
                .orElseThrow(() -> new IllegalArgumentException("Credor não encontrado."));

        r.setImovel(imovel);
        r.setCredor(credor);
        r.setTipo(f.getTipo());
        r.setValor(f.getValor());
        r.setDataInicio(f.getDataInicio());
        r.setDataFim(f.getTipo() == TipoPagamento.ATO ? null : f.getDataFim());
        regraRepository.save(r);
    }

    @Transactional
    public void excluirRegra(Long imovelId, Long regraId) {
        regraRepository.delete(buscarRegra(imovelId, regraId));
    }

    /** Soma dos valores por parcela já distribuídos entre os credores, por tipo de regra. */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> distribuido(Long imovelId, Long ignorarRegraId) {
        Map<String, BigDecimal> mapa = new LinkedHashMap<>();
        for (TipoPagamento t : TipoPagamento.values()) {
            mapa.put(t.name(), BigDecimal.ZERO);
        }
        for (RegraPagamento r : regraRepository.findByImovelId(imovelId)) {
            if (ignorarRegraId != null && ignorarRegraId.equals(r.getId())) {
                continue;
            }
            mapa.merge(r.getTipo().name(), naoNulo(r.getValor()), BigDecimal::add);
        }
        return mapa;
    }

    /** Agrupa as regras (já ordenadas por tipo) para exibir cada tipo com o seu subtotal. */
    public List<GrupoRegras> agrupar(List<RegraPagamento> regras) {
        Map<TipoPagamento, GrupoRegras> grupos = new LinkedHashMap<>();
        for (RegraPagamento r : regras) {
            grupos.computeIfAbsent(r.getTipo(), GrupoRegras::new).adicionar(r);
        }
        return new ArrayList<>(grupos.values());
    }

    public Conferencia conferir(Imovel imovel, List<RegraPagamento> regras) {
        Conferencia c = new Conferencia();
        Set<YearMonth> mesesMensais = new HashSet<>();
        Set<Integer> anosAnuais = new HashSet<>();

        for (RegraPagamento r : regras) {
            BigDecimal valor = naoNulo(r.getValor());
            long qtd = r.getQuantidadeParcelas();
            BigDecimal total = valor.multiply(BigDecimal.valueOf(qtd));

            switch (r.getTipo()) {
                case ATO -> c.somarAto(total);
                case MENSAL -> {
                    c.somarMensal(total);
                    if (r.getDataInicio() != null && qtd > 0) {
                        YearMonth inicio = YearMonth.from(r.getDataInicio());
                        for (long i = 0; i < qtd; i++) {
                            mesesMensais.add(inicio.plusMonths(i));
                        }
                    }
                }
                case ANUAL -> {
                    c.somarAnual(total);
                    if (r.getDataInicio() != null && qtd > 0) {
                        for (long i = 0; i < qtd; i++) {
                            anosAnuais.add(r.getDataInicio().plusYears(i).getYear());
                        }
                    }
                }
            }
        }

        BigDecimal mediaMensal = calcularMedia(c.getTotalMensal(), mesesMensais.size());
        BigDecimal mediaAnual = calcularMedia(c.getTotalAnual(), anosAnuais.size());

        BigDecimal totalMensalEsperado = calcularTotalMensalEsperado(imovel);
        BigDecimal anualEsperado = imovel.isPossuiAnuais() ? imovel.getValorAnual() : BigDecimal.ZERO;
        BigDecimal totalAnualEsperado = calcularTotalAnualEsperado(imovel);

        String detalheMensal = formatarPeriodo(mesesMensais.size(), "mês", "meses");
        String detalheAnual = formatarPeriodo(anosAnuais.size(), "ano", "anos");

        c.adicionar(item("Ato (total)", null, imovel.getValorAto(), c.getTotalAto(), BigDecimal.ZERO));
        c.adicionar(item("Mensal (média/mês)", detalheMensal, imovel.getValorMensal(), mediaMensal, TOLERANCIA_MEDIA));
        c.adicionar(item("Mensal (total)", detalheMensal, totalMensalEsperado, c.getTotalMensal(), BigDecimal.ZERO));
        c.adicionar(item("Anual (média/ano)", detalheAnual, anualEsperado, mediaAnual, TOLERANCIA_MEDIA));
        c.adicionar(item("Anual (total)", detalheAnual, totalAnualEsperado, c.getTotalAnual(), BigDecimal.ZERO));
        return c;
    }

    private RegraPagamento buscarRegra(Long imovelId, Long regraId) {
        return regraRepository.findById(regraId)
                .filter(r -> r.getImovel().getId().equals(imovelId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Regra não encontrada."));
    }

    private static BigDecimal calcularMedia(BigDecimal total, int competencias) {
        if (competencias <= 0) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(competencias), 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal calcularTotalMensalEsperado(Imovel imovel) {
        if (imovel.getValorMensal() == null || imovel.getDataAto() == null || imovel.getMensaisAte() == null) {
            return null;
        }
        YearMonth inicio = YearMonth.from(imovel.getDataAto()).plusMonths(1);
        YearMonth fim = YearMonth.from(imovel.getMensaisAte());
        if (fim.isBefore(inicio)) {
            return BigDecimal.ZERO;
        }
        long meses = ChronoUnit.MONTHS.between(inicio, fim) + 1;
        return imovel.getValorMensal().multiply(BigDecimal.valueOf(meses));
    }

    private static BigDecimal calcularTotalAnualEsperado(Imovel imovel) {
        if (!imovel.isPossuiAnuais()) {
            return BigDecimal.ZERO;
        }
        if (imovel.getValorAnual() == null || imovel.getDataAto() == null
                || imovel.getMensaisAte() == null || imovel.getMesAnual() == null) {
            return null;
        }
        int mesAnual = imovel.getMesAnual();
        if (mesAnual < 1 || mesAnual > 12) {
            return null;
        }
        YearMonth inicio = YearMonth.from(imovel.getDataAto()).plusMonths(1);
        YearMonth fim = YearMonth.from(imovel.getMensaisAte());
        if (fim.isBefore(inicio)) {
            return BigDecimal.ZERO;
        }
        long ocorrencias = 0;
        for (int ano = inicio.getYear(); ano <= fim.getYear(); ano++) {
            YearMonth competenciaAnual = YearMonth.of(ano, mesAnual);
            if (!competenciaAnual.isBefore(inicio) && !competenciaAnual.isAfter(fim)) {
                ocorrencias++;
            }
        }
        return imovel.getValorAnual().multiply(BigDecimal.valueOf(ocorrencias));
    }

    private static String formatarPeriodo(int quantidade, String singular, String plural) {
        if (quantidade <= 0) {
            return null;
        }
        return quantidade + " " + (quantidade == 1 ? singular : plural);
    }

    private static Conferencia.Item item(String rotulo, String detalhe, BigDecimal esperado,
                                         BigDecimal encontrado, BigDecimal tolerancia) {
        String situacao;
        if (esperado == null) {
            situacao = encontrado.signum() == 0 ? "VAZIO" : "SEM_REFERENCIA";
        } else if (encontrado.subtract(esperado).abs().compareTo(tolerancia) <= 0) {
            situacao = "OK";
        } else {
            situacao = encontrado.compareTo(esperado) < 0 ? "FALTA" : "EXCEDE";
        }
        return new Conferencia.Item(rotulo, detalhe, esperado, encontrado, situacao);
    }

    private static BigDecimal naoNulo(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}