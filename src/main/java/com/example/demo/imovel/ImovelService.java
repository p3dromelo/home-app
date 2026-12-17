package com.example.demo.imovel;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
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
        f.setCep(formatarCep(i.getCep()));
        f.setLogradouro(i.getLogradouro());
        f.setNumeroEndereco(i.getNumeroEndereco());
        f.setComplemento(i.getComplemento());
        f.setBairro(i.getBairro());
        f.setCidade(i.getCidade());
        f.setUf(i.getUf());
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
        i.setCep(somenteDigitos(f.getCep()));
        i.setLogradouro(vazioParaNulo(f.getLogradouro()));
        i.setNumeroEndereco(vazioParaNulo(f.getNumeroEndereco()));
        i.setComplemento(vazioParaNulo(f.getComplemento()));
        i.setBairro(vazioParaNulo(f.getBairro()));
        i.setCidade(vazioParaNulo(f.getCidade()));
        String uf = vazioParaNulo(f.getUf());
        i.setUf(uf == null ? null : uf.toUpperCase(Locale.ROOT));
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

        private static String somenteDigitos(String s) {
        if (s == null) {
            return null;
        }
        String digitos = s.replaceAll("\\D", "");
        return digitos.isEmpty() ? null : digitos;
    }

    private static String formatarCep(String cep) {
        return (cep != null && cep.length() == 8) ? cep.substring(0, 5) + "-" + cep.substring(5) : cep;
    }
}