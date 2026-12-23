package com.example.demo.imovel;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ContasController {

    private final ImovelService imovelService;

    public ContasController(ImovelService imovelService) {
        this.imovelService = imovelService;
    }

    /** Atalho da barra lateral: com um só imóvel vai direto às contas dele. */
    @GetMapping("/contas")
    public String contas() {
        List<Imovel> imoveis = imovelService.listar();
        if (imoveis.size() == 1) {
            return "redirect:/imoveis/" + imoveis.get(0).getId() + "/lancamentos";
        }
        return "redirect:/imoveis";
    }
}