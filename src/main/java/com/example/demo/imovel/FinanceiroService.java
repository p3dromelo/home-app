package com.example.demo.imovel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FinanceiroService {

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
        BigDecimal somaAto = BigDecimal.ZERO;
        BigDecimal somaMensal = BigDecimal.ZERO;
        BigDecimal somaAnual = BigDecimal.ZERO;

        for (RegraPagamento r : regras) {
            BigDecimal valor = naoNulo(r.getValor());
            BigDecimal total = valor.multiply(BigDecimal.valueOf(r.getQuantidadeParcelas()));
            switch (r.getTipo()) {
                case ATO -> {
                    somaAto = somaAto.add(valor);
                    c.somarAto(total);
                }
                case MENSAL -> {
                    somaMensal = somaMensal.add(valor);
                    c.somarMensal(total);
                }
                case ANUAL -> {
                    somaAnual = somaAnual.add(valor);
                    c.somarAnual(total);
                }
            }
        }

        BigDecimal anualEsperado = imovel.isPossuiAnuais() ? imovel.getValorAnual() : BigDecimal.ZERO;
        c.adicionar(item("Ato (total)", imovel.getValorAto(), somaAto));
        c.adicionar(item("Mensal (por mês)", imovel.getValorMensal(), somaMensal));
        c.adicionar(item("Anual (por ano)", anualEsperado, somaAnual));
        return c;
    }

    private RegraPagamento buscarRegra(Long imovelId, Long regraId) {
        return regraRepository.findById(regraId)
                .filter(r -> r.getImovel().getId().equals(imovelId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Regra não encontrada."));
    }

    private static Conferencia.Item item(String rotulo, BigDecimal esperado, BigDecimal encontrado) {
        String situacao;
        if (esperado == null) {
            situacao = encontrado.signum() == 0 ? "VAZIO" : "SEM_REFERENCIA";
        } else {
            int comparacao = encontrado.compareTo(esperado);
            if (comparacao == 0) {
                situacao = "OK";
            } else {
                situacao = comparacao < 0 ? "FALTA" : "EXCEDE";
            }
        }
        return new Conferencia.Item(rotulo, esperado, encontrado, situacao);
    }

    private static BigDecimal naoNulo(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}