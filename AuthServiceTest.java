package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.PerfilUsuario;
import br.edu.unifan.medstock.model.Usuario;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários de autenticação e perfis em {@link AuthService}.
 */
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        MedStockRepository repository = new MedStockRepository(null);
        repository.getUsuarios().add(new Usuario(
                "usr-1", "Ana Paula Souza", "farmacia@unifan.edu.br", "123456",
                PerfilUsuario.ADMIN_FARMACIA, "CRF-GO 8412"
        ));
        authService = new AuthService(repository);
    }

    @Test
    void deveAutenticarUsuarioComEmailCaseInsensitiveEEspacos() {
        Optional<Usuario> result = authService.autenticar("  FARMACIA@UNIFAN.EDU.BR ", "123456");

        assertTrue(result.isPresent());
        assertEquals(PerfilUsuario.ADMIN_FARMACIA, result.get().getPerfil());
        assertEquals("Farmacêutico / Estoque", result.get().getPerfil().getDescricao());
    }

    @Test
    void deveRecusarCredenciaisInvalidasOuNulas() {
        assertTrue(authService.autenticar("farmacia@unifan.edu.br", "errada").isEmpty());
        assertTrue(authService.autenticar("desconhecido@unifan.edu.br", "123456").isEmpty());
        assertTrue(authService.autenticar(null, "123456").isEmpty());
        assertTrue(authService.autenticar("   ", "123456").isEmpty());
        assertTrue(authService.autenticar("farmacia@unifan.edu.br", null).isEmpty());
    }
}

