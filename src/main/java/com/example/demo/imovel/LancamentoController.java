package com.example.demo.imovel;

import jakarta.validation.Valid;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/imoveis/{imovelId}/lancamentos")
public class LancamentoController {

    private static final int TAMANHO_PAGINA = 10;
    private static final String VIEW_PAGAMENTO = "lancamentos/pagamento";
    private static final String ATTR_IMOVEL = "imovel";
    private static final String ATTR_FORM = "form";
    private static final String ATTR_LANCAMENTO = "lancamento";

    private final LancamentoService service;
    private final ComprovanteService comprovanteService;

    public LancamentoController(LancamentoService service, ComprovanteService comprovanteService) {
        this.service = service;
        this.comprovanteService = comprovanteService;
    }

    @GetMapping
    public String lista(@PathVariable Long imovelId,
                        @RequestParam(required = false) String situacao,
                        @RequestParam(defaultValue = "1") int pagina,
                        Model model) {
        List<Lancamento> todos = service.listar(imovelId);
        SituacaoLancamento filtro = converter(situacao);
        Pagina<Lancamento> pagAtual = Pagina.de(service.filtrar(todos, filtro), pagina, TAMANHO_PAGINA);

        model.addAttribute(ATTR_IMOVEL, service.buscarImovel(imovelId));
        model.addAttribute("lancamentos", pagAtual.getItens());
        model.addAttribute("pagina", pagAtual);
        model.addAttribute("anexos", comprovanteService.contar(pagAtual.getItens()));
        model.addAttribute("resumo", service.resumir(todos));
        model.addAttribute("filtro", filtro == null ? "TODOS" : filtro.name());
        model.addAttribute("existem", !todos.isEmpty());
        return "lancamentos/lista";
    }

    @GetMapping("/gerar")
    public String previa(@PathVariable Long imovelId, Model model) {
        model.addAttribute(ATTR_IMOVEL, service.buscarImovel(imovelId));
        model.addAttribute("previsao", service.prever(imovelId));
        return "lancamentos/gerar";
    }

    @PostMapping("/gerar")
    public String gerar(@PathVariable Long imovelId) {
        int criados = service.gerar(imovelId);
        return "redirect:/imoveis/" + imovelId + "/lancamentos?gerados=" + criados;
    }

    @GetMapping("/{lancamentoId}/pagamento")
    public String pagamento(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                            @RequestParam(required = false) String situacao,
                            @RequestParam(defaultValue = "1") int pagina,
                            Model model) {
        Lancamento l = service.buscarLancamento(imovelId, lancamentoId);
        PagamentoForm form = new PagamentoForm();
        form.setDataPagamento(l.isPago() ? l.getDataPagamento() : LocalDate.now(Lancamento.ZONA));
        form.setValorPago(l.isPago() && l.getValorPago() != null ? l.getValorPago() : l.getValorPrevisto());
        form.setObservacao(l.getObservacao());
        model.addAttribute(ATTR_FORM, form);
        prepararApoio(model, imovelId, l, situacao, pagina);
        return VIEW_PAGAMENTO;
    }

    @PostMapping("/{lancamentoId}/pagamento")
    public String registrar(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                            @RequestParam(required = false) String situacao,
                            @RequestParam(defaultValue = "1") int pagina,
                            @Valid @ModelAttribute(ATTR_FORM) PagamentoForm form,
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            prepararApoio(model, imovelId, service.buscarLancamento(imovelId, lancamentoId), situacao, pagina);
            return VIEW_PAGAMENTO;
        }
        service.registrarPagamento(imovelId, lancamentoId, form);
        return "redirect:/imoveis/" + imovelId + "/lancamentos?pago" + retorno(situacao, pagina);
    }

    @PostMapping("/{lancamentoId}/desfazer")
    public String desfazer(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                           @RequestParam(required = false) String situacao,
                           @RequestParam(defaultValue = "1") int pagina) {
        service.desfazerPagamento(imovelId, lancamentoId);
        return "redirect:/imoveis/" + imovelId + "/lancamentos?desfeito" + retorno(situacao, pagina);
    }

    private void prepararApoio(Model model, Long imovelId, Lancamento lancamento,
                               String situacao, int pagina) {
        SituacaoLancamento filtro = converter(situacao);
        model.addAttribute(ATTR_IMOVEL, service.buscarImovel(imovelId));
        model.addAttribute(ATTR_LANCAMENTO, lancamento);
        model.addAttribute("filtro", filtro == null ? "TODOS" : filtro.name());
        model.addAttribute("paginaVolta", Math.max(1, pagina));
    }

    /** Parâmetros para voltar à mesma página e ao mesmo filtro da lista. */
    private static String retorno(String situacao, int pagina) {
        SituacaoLancamento filtro = converter(situacao);
        return "&situacao=" + (filtro == null ? "TODOS" : filtro.name()) + "&pagina=" + Math.max(1, pagina);
    }

    private static SituacaoLancamento converter(String valor) {
        if (valor == null) {
            return null;
        }
        try {
            return SituacaoLancamento.valueOf(valor.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}