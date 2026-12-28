package com.example.demo.imovel;

import jakarta.validation.Valid;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/imoveis/{imovelId}/financeiro")
public class FinanceiroController {

    private static final String VIEW_RESUMO = "financeiro/resumo";
    private static final String VIEW_REGRA = "financeiro/regra";
    private static final String ATTR_FORM = "form";

    private final FinanceiroService service;

    public FinanceiroController(FinanceiroService service) {
        this.service = service;
    }

    @GetMapping
    public String resumo(@PathVariable Long imovelId, Model model) {
        Imovel imovel = service.buscarImovel(imovelId);
        List<RegraPagamento> regras = service.listarRegras(imovelId);
        model.addAttribute("imovel", imovel);
        model.addAttribute("mesAnualNome", nomeDoMes(imovel.getMesAnual()));
        model.addAttribute("regras", regras);
        model.addAttribute("grupos", service.agrupar(regras));
        model.addAttribute("conferencia", service.conferir(imovel, regras));
        return VIEW_RESUMO;
    }

    @GetMapping("/regras/nova")
    public String nova(@PathVariable Long imovelId, Model model) {
        model.addAttribute(ATTR_FORM, new RegraForm());
        prepararApoio(model, imovelId, null);
        return VIEW_REGRA;
    }

    @GetMapping("/regras/{regraId}/editar")
    public String editar(@PathVariable Long imovelId, @PathVariable Long regraId, Model model) {
        model.addAttribute(ATTR_FORM, service.carregarRegra(imovelId, regraId));
        prepararApoio(model, imovelId, regraId);
        return VIEW_REGRA;
    }

    @PostMapping("/regras")
    public String criar(@PathVariable Long imovelId,
                        @Valid @ModelAttribute(ATTR_FORM) RegraForm form,
                        BindingResult result, Model model) {
        form.setId(null);
        return salvar(imovelId, form, result, model);
    }

    @PostMapping("/regras/{regraId}")
    public String atualizar(@PathVariable Long imovelId, @PathVariable Long regraId,
                            @Valid @ModelAttribute(ATTR_FORM) RegraForm form,
                            BindingResult result, Model model) {
        form.setId(regraId);
        return salvar(imovelId, form, result, model);
    }

    @PostMapping("/regras/{regraId}/excluir")
    public String excluir(@PathVariable Long imovelId, @PathVariable Long regraId) {
        service.excluirRegra(imovelId, regraId);
        return "redirect:/imoveis/" + imovelId + "/financeiro?excluida";
    }

    private String salvar(Long imovelId, RegraForm form, BindingResult result, Model model) {
        validar(form, result);
        if (result.hasErrors()) {
            prepararApoio(model, imovelId, form.getId());
            return VIEW_REGRA;
        }
        service.salvarRegra(imovelId, form);
        return "redirect:/imoveis/" + imovelId + "/financeiro?salva";
    }

    /** Dados de apoio do formulário; o que já foi distribuído desconsidera a regra em edição. */
    private void prepararApoio(Model model, Long imovelId, Long ignorarRegraId) {
        model.addAttribute("imovel", service.buscarImovel(imovelId));
        model.addAttribute("credores", service.listarCredores());
        model.addAttribute("tipos", TipoPagamento.values());
        model.addAttribute("distribuido", service.distribuido(imovelId, ignorarRegraId));
    }

    
    private static String nomeDoMes(Integer mes) {
        if (mes == null || mes < 1 || mes > 12) {
            return null;
        }
        return Month.of(mes).getDisplayName(TextStyle.FULL, Locale.forLanguageTag("pt-BR"));
    }

    private void validar(RegraForm f, BindingResult r) {
        TipoPagamento tipo = f.getTipo();
        if (tipo == null) {
            return;
        }
        if (f.getValor() == null && !r.hasFieldErrors("valor")) {
            r.rejectValue("valor", "valor.obrigatorio", "Informe o valor.");
        }
        if (tipo != TipoPagamento.ATO) {
            if (f.getDataFim() == null && !r.hasFieldErrors("dataFim")) {
                r.rejectValue("dataFim", "fim.obrigatorio", "Informe o último vencimento.");
            } else if (f.getDataFim() != null && f.getDataInicio() != null
                    && f.getDataFim().isBefore(f.getDataInicio())) {
                r.rejectValue("dataFim", "fim.anterior",
                        "O último vencimento não pode ser anterior ao primeiro.");
            }
        }
    }
}