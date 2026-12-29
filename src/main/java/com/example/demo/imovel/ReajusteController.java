package com.example.demo.imovel;

import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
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
@RequestMapping("/imoveis/{imovelId}/lancamentos")
public class ReajusteController {

    private static final String VIEW_EDITAR = "lancamentos/editar";
    private static final String VIEW_REAJUSTE = "lancamentos/reajuste";
    private static final String ATTR_FORM = "form";

    private final ReajusteService reajusteService;
    private final LancamentoService lancamentoService;
    private final FinanceiroService financeiroService;

    public ReajusteController(ReajusteService reajusteService,
                              LancamentoService lancamentoService,
                              FinanceiroService financeiroService) {
        this.reajusteService = reajusteService;
        this.lancamentoService = lancamentoService;
        this.financeiroService = financeiroService;
    }

    @GetMapping("/{lancamentoId}/editar")
    public String editar(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                         @RequestParam(defaultValue = "TODOS") String situacao,
                         @RequestParam(defaultValue = "1") int pagina,
                         Model model) {
        Lancamento l = lancamentoService.buscarLancamento(imovelId, lancamentoId);
        EdicaoForm form = new EdicaoForm();
        form.setValor(l.getValorPrevisto());
        form.setVencimento(l.getDataVencimento());
        model.addAttribute(ATTR_FORM, form);
        prepararEdicao(model, imovelId, l, situacao, pagina);
        return VIEW_EDITAR;
    }

    @PostMapping("/{lancamentoId}/editar")
    public String salvar(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                         @RequestParam(defaultValue = "TODOS") String situacao,
                         @RequestParam(defaultValue = "1") int pagina,
                         @Valid @ModelAttribute(ATTR_FORM) EdicaoForm form,
                         BindingResult result, Principal principal, Model model) {
        if (!result.hasErrors()) {
            try {
                reajusteService.editar(imovelId, lancamentoId, form, principal.getName());
                return "redirect:/imoveis/" + imovelId + "/lancamentos?alterado&situacao="
                        + filtroSeguro(situacao) + "&pagina=" + Math.max(1, pagina);
            } catch (IllegalArgumentException | IllegalStateException e) {
                result.reject("edicao", e.getMessage());
            }
        }
        prepararEdicao(model, imovelId,
                lancamentoService.buscarLancamento(imovelId, lancamentoId), situacao, pagina);
        return VIEW_EDITAR;
    }

    @GetMapping("/reajuste")
    public String reajuste(@PathVariable Long imovelId, Model model) {
        ReajusteForm form = new ReajusteForm();
        form.setDesde(LocalDate.now(Lancamento.ZONA));
        model.addAttribute(ATTR_FORM, form);
        prepararReajuste(model, imovelId);
        return VIEW_REAJUSTE;
    }

    @PostMapping("/reajuste")
    public String reajustar(@PathVariable Long imovelId,
                            @Valid @ModelAttribute(ATTR_FORM) ReajusteForm form,
                            BindingResult result,
                            @RequestParam(defaultValue = "previa") String acao,
                            @RequestParam(required = false) String assinatura,
                            Principal principal, Model model) {
        validar(form, result);
        prepararReajuste(model, imovelId);
        if (result.hasErrors()) {
            return VIEW_REAJUSTE;
        }
        PreviaReajuste previa = reajusteService.prever(imovelId, form);
        String atual = form.gerarAssinatura();
        if ("confirmar".equals(acao) && previa.getQuantidade() > 0) {
            if (atual.equals(assinatura)) {
                int alterados = reajusteService.aplicar(imovelId, form, principal.getName());
                return "redirect:/imoveis/" + imovelId + "/lancamentos?reajustados=" + alterados;
            }
            model.addAttribute("aviso", "Os dados mudaram depois da prévia. Confira a nova prévia e confirme.");
        }
        model.addAttribute("previa", previa);
        model.addAttribute("assinatura", atual);
        return VIEW_REAJUSTE;
    }

    private void validar(ReajusteForm f, BindingResult r) {
        if (f.getModo() == ModoReajuste.VALOR && f.getValor() == null && !r.hasFieldErrors("valor")) {
            r.rejectValue("valor", "valor.obrigatorio", "Informe o novo valor.");
        }
        if (f.getModo() == ModoReajuste.PERCENTUAL && !r.hasFieldErrors("percentual")
                && (f.getPercentual() == null || f.getPercentual().signum() == 0)) {
            r.rejectValue("percentual", "percentual.obrigatorio", "Informe o percentual, diferente de zero.");
        }
    }

    private void prepararEdicao(Model model, Long imovelId, Lancamento l, String situacao, int pagina) {
        model.addAttribute("imovel", lancamentoService.buscarImovel(imovelId));
        model.addAttribute("lancamento", l);
        model.addAttribute("historico", reajusteService.historico(l.getId()));
        model.addAttribute("filtro", filtroSeguro(situacao));
        model.addAttribute("paginaVolta", Math.max(1, pagina));
    }

    private void prepararReajuste(Model model, Long imovelId) {
        model.addAttribute("imovel", lancamentoService.buscarImovel(imovelId));
        model.addAttribute("credores", financeiroService.listarCredores());
        model.addAttribute("tipos", TipoPagamento.values());
        model.addAttribute("modos", ModoReajuste.values());
    }

    /** Só devolve para a URL um filtro conhecido. */
    private static String filtroSeguro(String situacao) {
        for (SituacaoLancamento s : SituacaoLancamento.values()) {
            if (s.name().equalsIgnoreCase(situacao)) {
                return s.name();
            }
        }
        return "TODOS";
    }
}