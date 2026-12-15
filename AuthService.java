package br.edu.unifan.medstock.service;

import br.edu.unifan.medstock.model.Usuario;
import br.edu.unifan.medstock.repository.MedStockRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * Serviço de autenticação e consulta de usuários do sistema.
 */
public class AuthService {
    private final MedStockRepository repository;

    /**
     * Cria uma instância do serviço de autenticação.
     *
     * @param repository repositório central de dados
     */
    public AuthService(MedStockRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repositório obrigatório.");
    }

    /**
     * Autentica um usuário por e-mail institucional (case-insensitive) e senha.
     *
     * @param email e-mail informado pelo usuário
     * @param senha senha informada pelo usuário
     * @return {@link Optional} com o usuário autenticado ou vazio em caso de credenciais inválidas
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null) {
            return Optional.empty();
        }
        return repository.findUsuarioByEmail(email.trim())
                .filter(u -> Objects.equals(u.getSenha(), senha));
    }
}
