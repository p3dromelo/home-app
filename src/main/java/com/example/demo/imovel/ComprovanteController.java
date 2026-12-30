package com.example.demo.imovel;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/imoveis/{imovelId}/lancamentos/{lancamentoId}/comprovantes")
public class ComprovanteController {

    private final ComprovanteService comprovanteService;
    private final LancamentoService lancamentoService;

    public ComprovanteController(ComprovanteService comprovanteService,
                                 LancamentoService lancamentoService) {
        this.comprovanteService = comprovanteService;
        this.lancamentoService = lancamentoService;
    }

    @GetMapping
    public String listar(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                         @RequestParam(defaultValue = "TODOS") String situacao,
                         @RequestParam(defaultValue = "1") int pagina,
                         Model model) {
        model.addAttribute("imovel", lancamentoService.buscarImovel(imovelId));
        model.addAttribute("lancamento", lancamentoService.buscarLancamento(imovelId, lancamentoId));
        model.addAttribute("comprovantes", comprovanteService.listar(imovelId, lancamentoId));
        model.addAttribute("filtro", filtroSeguro(situacao));
        model.addAttribute("paginaVolta", Math.max(1, pagina));
        return "lancamentos/comprovantes";
    }

    @PostMapping
    public String anexar(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                         @RequestParam(defaultValue = "TODOS") String situacao,
                         @RequestParam(defaultValue = "1") int pagina,
                         @RequestParam("arquivo") MultipartFile arquivo,
                         Principal principal, RedirectAttributes redirect) {
        String resultado = "&anexado";
        try {
            comprovanteService.anexar(imovelId, lancamentoId, arquivo, principal.getName());
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            resultado = "";
        }
        return voltar(imovelId, lancamentoId, situacao, pagina) + resultado;
    }

    @GetMapping("/{comprovanteId}")
    public ResponseEntity<Resource> abrir(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                                          @PathVariable Long comprovanteId) {
        ComprovanteService.Arquivo arquivo = comprovanteService.abrir(imovelId, lancamentoId, comprovanteId);
        ContentDisposition disposicao = ContentDisposition.inline()
                .filename(arquivo.nome(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(arquivo.tipo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicao.toString())
                .body(new FileSystemResource(arquivo.caminho()));
    }

    @PostMapping("/{comprovanteId}/excluir")
    public String excluir(@PathVariable Long imovelId, @PathVariable Long lancamentoId,
                          @PathVariable Long comprovanteId,
                          @RequestParam(defaultValue = "TODOS") String situacao,
                          @RequestParam(defaultValue = "1") int pagina,
                          @RequestParam(required = false) String origem) {
        comprovanteService.excluir(imovelId, lancamentoId, comprovanteId);
        if ("pagamento".equals(origem)) {
            return "redirect:/imoveis/" + imovelId + "/lancamentos/" + lancamentoId
                    + "/pagamento?situacao=" + filtroSeguro(situacao)
                    + "&pagina=" + Math.max(1, pagina) + "&excluido";
        }
        return voltar(imovelId, lancamentoId, situacao, pagina) + "&excluido";
    }

    private static String voltar(Long imovelId, Long lancamentoId, String situacao, int pagina) {
        return "redirect:/imoveis/" + imovelId + "/lancamentos/" + lancamentoId
                + "/comprovantes?situacao=" + filtroSeguro(situacao) + "&pagina=" + Math.max(1, pagina);
    }

    private static String filtroSeguro(String situacao) {
        for (SituacaoLancamento s : SituacaoLancamento.values()) {
            if (s.name().equalsIgnoreCase(situacao)) {
                return s.name();
            }
        }
        return "TODOS";
    }
}