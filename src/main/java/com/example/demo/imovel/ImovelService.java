package com.example.demo.imovel;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ImovelService {

    private final ImovelRepository repository;

    public ImovelService(ImovelRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Imovel> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public ImovelForm carregarForm(Long id) {
        Imovel i = buscar(id);
        ImovelForm f = new ImovelForm();
        f.setId(i.getId());
        f.setNome(i.getNome());
        f.setAndar(i.getAndar());
        f.setNumeroUnidade(i.getNumeroUnidade());
        f.setValorTotal(i.getValorTotal());
        f.setValorFinanciado(i.getValorFinanciado());
        f.setValorAto(i.getValorAto());
        f.setDataAto(i.getDataAto());
        f.setValorMensal(i.getValorMensal());
        f.setMensaisAte(i.getMensaisAte() == null ? null : YearMonth.from(i.getMensaisAte()).toString());
        f.setPossuiAnuais(i.isPossuiAnuais());
        f.setValorAnual(i.getValorAnual());
        f.setMesAnual(i.getMesAnual());
        f.setPossuiTaxaEntrega(i.isPossuiTaxaEntrega());
        f.setValorTaxaEntrega(i.getValorTaxaEntrega());
        f.setCobraEvolucaoObra(i.isCobraEvolucaoObra());
        return f;
    }

    @Transactional
    public Imovel salvar(ImovelForm f) {
        Imovel i = f.getId() == null ? new Imovel() : buscar(f.getId());

        i.setNome(f.getNome().trim());
        i.setAndar(f.getAndar());
        i.setNumeroUnidade(vazioParaNulo(f.getNumeroUnidade()));
        i.setValorTotal(f.getValorTotal());
        i.setValorFinanciado(f.getValorFinanciado() == null ? BigDecimal.ZERO : f.getValorFinanciado());
        i.setValorAto(f.getValorAto());
        i.setDataAto(f.getDataAto());
        i.setValorMensal(f.getValorMensal());
        i.setMensaisAte(vazioParaNulo(f.getMensaisAte()) == null
                ? null
                : YearMonth.parse(f.getMensaisAte().trim()).atDay(1));

        i.setPossuiAnuais(f.isPossuiAnuais());
        i.setValorAnual(f.isPossuiAnuais() ? f.getValorAnual() : null);
        i.setMesAnual(f.isPossuiAnuais() ? f.getMesAnual() : null);

        i.setPossuiTaxaEntrega(f.isPossuiTaxaEntrega());
        i.setValorTaxaEntrega(f.isPossuiTaxaEntrega() ? f.getValorTaxaEntrega() : null);

        i.setCobraEvolucaoObra(f.isCobraEvolucaoObra());
        return repository.save(i);
    }

    /** Campo mês do navegador chega como aaaa-mm; vazio é aceito. */
    public static boolean mesValido(String valor) {
        if (valor == null || valor.isBlank()) {
            return true;
        }
        try {
            YearMonth.parse(valor.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private Imovel buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imóvel não encontrado."));
    }

    private static String vazioParaNulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}