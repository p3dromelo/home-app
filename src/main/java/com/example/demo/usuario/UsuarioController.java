package com.example.demo.usuario;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final String VIEW_NOVO = "usuarios/novo";
    private static final String VIEW_SENHA = "usuarios/senha";
    private static final String ATTR_FORM = "form";
    private static final String ATTR_USUARIO = "usuario";
    private static final String REDIRECT_LISTA = "redirect:/usuarios";

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model, Principal principal) {
        model.addAttribute("usuarios", service.listar());
        model.addAttribute("emailLogado", principal.getName());
        return "usuarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute(ATTR_FORM, new NovoUsuarioForm());
        return VIEW_NOVO;
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute(ATTR_FORM) NovoUsuarioForm form,
                        BindingResult result) {
        if (!Objects.equals(form.getSenha(), form.getConfirmarSenha())) {
            result.rejectValue("confirmarSenha", "senha.diferente", "As senhas não conferem.");
        }
        if (result.hasErrors()) {
            return VIEW_NOVO;
        }
        try {
            service.criar(form.getNome(), form.getEmail(), form.getSenha(), form.getPerfil());
        } catch (IllegalArgumentException e) {
            result.reject("erro.criar", e.getMessage());
            return VIEW_NOVO;
        }
        return REDIRECT_LISTA + "?criado";
    }

    @PostMapping("/{id}/ativo")
    public String alterarAtivo(@PathVariable Long id, @RequestParam boolean ativo,
                               Principal principal, RedirectAttributes redirect) {
        try {
            service.alterarAtivo(id, ativo, principal.getName());
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return REDIRECT_LISTA;
        }
        return REDIRECT_LISTA + (ativo ? "?ativado" : "?desativado");
    }

    @GetMapping("/{id}/senha")
    public String senha(@PathVariable Long id, Model model) {
        model.addAttribute(ATTR_USUARIO, service.buscarPorId(id));
        model.addAttribute(ATTR_FORM, new SenhaForm());
        return VIEW_SENHA;
    }

    @PostMapping("/{id}/senha")
    public String redefinirSenha(@PathVariable Long id,
                                 @Valid @ModelAttribute(ATTR_FORM) SenhaForm form,
                                 BindingResult result, Model model) {
        if (!Objects.equals(form.getNovaSenha(), form.getConfirmarSenha())) {
            result.rejectValue("confirmarSenha", "senha.diferente", "As senhas não conferem.");
        }
        if (result.hasErrors()) {
            model.addAttribute(ATTR_USUARIO, service.buscarPorId(id));
            return VIEW_SENHA;
        }
        service.redefinirSenha(id, form.getNovaSenha());
        return REDIRECT_LISTA + "?senha";
    }
}