package com.example.demo.usuario;

import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AcessoController {

    private final UsuarioService service;

    public AcessoController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/login")
    public String login() {
        return service.semUsuarios() ? "redirect:/primeiro-acesso" : "login";
    }

    @GetMapping("/primeiro-acesso")
    public String primeiroAcesso(Model model) {
        if (!service.semUsuarios()) {
            return "redirect:/login";
        }
        model.addAttribute("form", new CadastroUsuarioForm());
        return "primeiro-acesso";
    }

    @PostMapping("/primeiro-acesso")
    public String criarAdmin(@Valid @ModelAttribute("form") CadastroUsuarioForm form,
                             BindingResult result) {
        if (!service.semUsuarios()) {
            return "redirect:/login";
        }
        if (!Objects.equals(form.getSenha(), form.getConfirmarSenha())) {
            result.rejectValue("confirmarSenha", "senha.diferente", "As senhas não conferem.");
        }
        if (result.hasErrors()) {
            return "primeiro-acesso";
        }
        try {
            service.criarPrimeiroAdmin(form.getNome(), form.getEmail(), form.getSenha());
        } catch (IllegalStateException | IllegalArgumentException e) {
            result.reject("erro", e.getMessage());
            return "primeiro-acesso";
        }
        return "redirect:/login?criado";
    }
}