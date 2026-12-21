package com.example.demo.imovel;

import jakarta.validation.Valid;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/imoveis")
public class ImovelController {
    
    private final CredorRepository credorRepository;
    private static final String VIEW_FORM = "imoveis/form";
    private static final String ATTR_FORM = "form";
    private static final String ATTR_MESES = "meses";
    private static final String ATTR_MENU = "menu";

    private final ImovelService service;

    public ImovelController(ImovelService service, CredorRepository credorRepository) {
        this.service = service;
        this.credorRepository = credorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("imoveis", service.listar());
        return "imoveis/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        ImovelForm form = new ImovelForm();
        model.addAttribute(ATTR_FORM, form);
        prepararTela(model, form);
        return VIEW_FORM;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        ImovelForm form = service.carregarForm(id);
        prepararTela(model, form);
        return VIEW_FORM;
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute(ATTR_FORM) ImovelForm form, BindingResult result, Model model) {
        form.setId(null);
        return salvar(form, result, model);
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute(ATTR_FORM) ImovelForm form, BindingResult result, Model model) {
        form.setId(id);
        return salvar(form, result, model);
    }

    private String salvar(ImovelForm form, BindingResult result, Model model) {
        validarRegras(form, result);
        if (result.hasErrors()) {
            prepararTela(model, form);
            return VIEW_FORM;
        }
        Imovel salvo = service.salvar(form);
        return "redirect:/imoveis/" + salvo.getId() + "/financeiro";
    }

    private static void prepararTela(Model model, ImovelForm form) {
        model.addAttribute(ATTR_MESES, meses());
        model.addAttribute(ATTR_MENU, form.getId() == null ? "novo" : "imoveis");
    }

    private void validarRegras(ImovelForm f, BindingResult r) {
        if (f.getValorTotal() != null && f.getValorFinanciado() != null 
            && f.getValorFinanciado().compareTo(f.getValorTotal()) > 0) {
        r.rejectValue("ValorFinanciado", "financiado.maior",
                "O valor financiado não pode ser maior que o valor total.");
        }
        if (f.isPossuiAnuais()) {
            if (f.getValorAnual() == null && !r.hasFieldErrors("valorAnual")) {
                r.rejectValue("valorAnual", "anual.valor", "Informe o valor da parcela anual.");
            }
            if (f.getMesAnual() == null && !r.hasFieldErrors("mesAnual")) {
                r.rejectValue("mesAnual", "anual.mes", "Escolha o mês da parcela anual.");
            }
        }
        if (f.isPossuiTaxaEntrega() && f.getValorTaxaEntrega() == null
                && !r.hasFieldErrors("valorTaxaEntrega")) {
            r.rejectValue("ValorTaxaEntrega", "taxa.valor", "Informe o valor da taxa de entrega.");
       }
       if (!ImovelService.mesValido(f.getMensaisAte())) {
            r.rejectValue("mensaisAte", "mes.invalido", "Informe um mês válido.");
       }
    }

    private static Map<Integer, String> meses() {
        Locale pt = Locale.forLanguageTag("pt-BR");
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) {
            String nome = Month.of(i).getDisplayName(TextStyle.FULL, pt);
            mapa.put(i, nome.substring(0, 1).toUpperCase(pt) + nome.substring(1));
        }
        return mapa;
    }   
}
