package com.example.demo.usuario;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new IllegalStateException("Já existe um usuário cadastrado.");
        }
        return criar(nome, email, senha, "ADMIN");
    }

    @Transactional
    public Usuario criar(String nome, String email, String senha, String perfil) {
        if (!"ADMIN".equals(perfil) && !"USUARIO".equals(perfil)) {
            throw new IllegalArgumentException("Perfil inválido.");
        }
        String emailNormalizado = email.trim().toLowerCase();
        if (repository.existsByEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }
        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setEmail(emailNormalizado);
        u.setSenhaHash(encoder.encode(senha));
        u.setPerfil(perfil);
        return repository.save(u);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return buscar(id);
    }

    @Transactional
    public void alterarAtivo(Long id, boolean ativo, String emailLogado) {
        Usuario u = buscar(id);
        if (!ativo && u.getEmail().equalsIgnoreCase(emailLogado)) {
            throw new IllegalArgumentException("Você não pode desativar a sua própria conta.");
        }
        u.setAtivo(ativo);
    }

    @Transactional
    public void redefinirSenha(Long id, String novaSenha) {
        Usuario u = buscar(id);
        u.setSenhaHash(encoder.encode(novaSenha));
    }

    @Transactional
    public void alterarPropriaSenha(String email, String senhaAtual, String novaSenha) {
        Usuario u = repository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        if (!encoder.matches(senhaAtual, u.getSenhaHash())) {
            throw new IllegalArgumentException("A senha atual está incorreta.");
        }
        u.setSenhaHash(encoder.encode(novaSenha));
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }
}