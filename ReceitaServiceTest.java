package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.Medicamento;
import br.edu.unifan.medstock.model.PerfilUsuario;
import br.edu.unifan.medstock.model.Receita;
import br.edu.unifan.medstock.model.Usuario;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.service.EstoqueService;
import br.edu.unifan.medstock.service.ReceitaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para emissão e dispensação de receitas em {@link ReceitaService}.
 */
class ReceitaServiceTest {

    private ReceitaService receitaService;
    private Usuario farmaceutico;

    @BeforeEach
    void setUp() {
        MedStockRepository repository = new MedStockRepository(null);
        farmaceutico = new Usuario("usr-1", "Ana", "farmacia@unifan.edu.br", "123", PerfilUsuario.ADMIN_FARMACIA, "CRF-1");
        Usuario medico = new Usuario("usr-2", "Dr. Carlos", "medico@unifan.edu.br", "123", PerfilUsuario.MEDICO, "CRM-1");
        Usuario paciente = new Usuario("usr-3", "Lucas", "paciente@unifan.edu.br", "123", PerfilUsuario.PACIENTE, "");

        repository.getUsuarios().add(farmaceutico);
        repository.getUsuarios().add(medico);
        repository.getUsuarios().add(paciente);

        EstoqueService estoqueService = new EstoqueService(repository);
        estoqueService.cadastrarMedicamento(new Medicamento(
                "med-1", "7891", "Amoxicilina 500mg", "Amoxicilina", "Antibiótico",
                "500mg", "Medley", "L1", "2028-01-01", 30, 10, "Cápsulas", "A1", true
        ), farmaceutico);

        receitaService = new ReceitaService(repository, estoqueService);
    }

    @Test
    void deveEmitirReceitaComCodigoSequencialEStatusPendente() {
        Receita r = receitaService.emitirReceita("usr-2", "usr-3", "med-1", 14, "1 cápsula 12/12h", 7);

        assertNotNull(r.getId());
        assertEquals("REC-2026-001", r.getCodigoReceita());
        assertEquals("PENDENTE", r.getStatus());
        assertEquals(1, receitaService.listarReceitas().size());
    }

    @Test
    void deveValidarErrosNaEmissaoEDuplaDispensacao() {
        assertThrows(IllegalArgumentException.class, () ->
                receitaService.emitirReceita("usr-2", "usr-3", "med-1", 0, "posologia", 5));
        assertThrows(IllegalArgumentException.class, () ->
                receitaService.emitirReceita("nao-existe", "usr-3", "med-1", 5, "posologia", 5));
        assertThrows(IllegalArgumentException.class, () ->
                receitaService.emitirReceita("usr-2", "nao-existe", "med-1", 5, "posologia", 5));
        assertThrows(IllegalArgumentException.class, () ->
                receitaService.emitirReceita("usr-2", "usr-3", "nao-existe", 5, "posologia", 5));

        Receita r = receitaService.emitirReceita("usr-2", "usr-3", "med-1", 10, "posologia", 5);
        receitaService.dispensarReceita(r.getId(), farmaceutico);

        assertThrows(IllegalStateException.class, () -> receitaService.dispensarReceita(r.getId(), farmaceutico));
        assertThrows(IllegalArgumentException.class, () -> receitaService.dispensarReceita("rec-inexistente", farmaceutico));
    }
}

