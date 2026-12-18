package com.example.demo.usuario;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/conta")
public class ContaController {

    private static final String VIEW_SENHA = "conta/senha";

    private final UsuarioService service;

    public ContaController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/senha")
    public String senha(Model model) {
        model.addAttribute("form", new SenhaForm());
        return VIEW_SENHA;
    }

    @PostMapping("/senha")
    public String alterar(@Valid @ModelAttribute("form") SenhaForm form,
                          BindingResult result, Principal principal) {
        if (form.getSenhaAtual() == null || form.getSenhaAtual().isBlank()) {
            result.rejectValue("senhaAtual", "senha.obrigatoria", "Informe a senha atual.");
        }
        if (!Objects.equals(form.getNovaSenha(), form.getConfirmarSenha())) {
            result.rejectValue("confirmarSenha", "senha.diferente", "As senhas não conferem.");
        }
        if (result.hasErrors()) {
            return VIEW_SENHA;
        }
        try {
            service.alterarPropriaSenha(principal.getName(), form.getSenhaAtual(), form.getNovaSenha());
        } catch (IllegalArgumentException e) {
            result.rejectValue("senhaAtual", "senha.incorreta", e.getMessage());
            return VIEW_SENHA;
        }
        return "redirect:/conta/senha?ok";
    }
}