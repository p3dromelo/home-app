package com.example.demo.imovel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReajusteService {

    private final LancamentoRepository lancamentoRepository;
    private final LancamentoAlteracaoRepository alteracaoRepository;

    public ReajusteService(LancamentoRepository lancamentoRepository,
                           LancamentoAlteracaoRepository alteracaoRepository) {
        this.lancamentoRepository = lancamentoRepository;
        this.alteracaoRepository = alteracaoRepository;
    }

    @Transactional(readOnly = true)
    public List<LancamentoAlteracao> historico(Long lancamentoId) {
        return alteracaoRepository.findByLancamentoIdOrderByCriadoEmDescIdDesc(lancamentoId);
    }

    @Transactional
    public void editar(Long imovelId, Long lancamentoId, EdicaoForm f, String usuario) {
        Lancamento l = lancamentoRepository.findByIdAndImovelId(lancamentoId, imovelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lançamento não encontrado."));
        if (l.isPago()) {
            throw new IllegalStateException("Desfaça o pagamento antes de alterar este lançamento.");
        }
        if (f.getValor().compareTo(l.getValorPrevisto()) == 0
                && f.getVencimento().equals(l.getDataVencimento())) {
            throw new IllegalArgumentException("Nada foi alterado.");
        }
        registrar(l, f.getValor(), f.getVencimento(), f.getMotivo(), usuario);
    }

    @Transactional(readOnly = true)
    public PreviaReajuste prever(Long imovelId, ReajusteForm f) {
        PreviaReajuste previa = new PreviaReajuste();
        for (Lancamento l : afetados(imovelId, f)) {
            previa.adicionar(l, novoValor(l, f));
        }
        return previa;
    }

    @Transactional
    public int aplicar(Long imovelId, ReajusteForm f, String usuario) {
        List<Lancamento> lista = afetados(imovelId, f);
        for (Lancamento l : lista) {
            registrar(l, novoValor(l, f), l.getDataVencimento(), f.getMotivo(), usuario);
        }
        return lista.size();
    }

    private void registrar(Lancamento l, BigDecimal valor, LocalDate vencimento,
                           String motivo, String usuario) {
        alteracaoRepository.save(new LancamentoAlteracao(l, valor, vencimento, motivo, usuario));
        l.setValorPrevisto(valor);
        l.setDataVencimento(vencimento);
    }

    /** Parcelas em aberto do credor e tipo, a partir da data, cujo valor realmente mudaria. */
    private List<Lancamento> afetados(Long imovelId, ReajusteForm f) {
        return lancamentoRepository.findByImovelIdOrderByDataVencimentoAscIdAsc(imovelId).stream()
                .filter(l -> !l.isPago())
                .filter(l -> l.getCredor().getId().equals(f.getCredorId()))
                .filter(l -> l.getTipo() == f.getTipo())
                .filter(l -> !l.getDataVencimento().isBefore(f.getDesde()))
                .filter(l -> novoValor(l, f).compareTo(l.getValorPrevisto()) != 0)
                .toList();
    }

    private static BigDecimal novoValor(Lancamento l, ReajusteForm f) {
        if (f.getModo() == ModoReajuste.VALOR) {
            return f.getValor().setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal fator = BigDecimal.ONE.add(f.getPercentual().movePointLeft(2));
        return l.getValorPrevisto().multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }
}