package com.example.demo.usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    
    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public boolean semUsuarios() {
        return repository.count() == 0;
    }

    @Transactional 
    public Usuario criarPrimeiroAdmin(String nome, String email, String senha) {
        if (!semUsuarios()) {
            throw new IllegalStateException("Já existe um usuário cadastrado");
        }
        return criar(nome, email, senha, "ADMIN");
    }

    @Transactional
    public Usuario criar(String nome, String email, String senha, String perfil) {
        String emailNormalizado = email.trim().toLowerCase();
        if (repository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado");
        }
        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setEmail(emailNormalizado);
        u.setSenhaHash(encoder.encode(senha));
        u.setPerfil(perfil);
        return repository.save(u);
    } 
}
