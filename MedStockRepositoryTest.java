package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.*;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.service.AlarmeService;
import br.edu.unifan.medstock.service.EstoqueService;
import br.edu.unifan.medstock.service.ReceitaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de persistência e carregamento em disco para {@link MedStockRepository}.
 */
class MedStockRepositoryTest {

    @Test
    void deveSalvarERecarregarTodasAsEntidadesEmDisco(@TempDir Path tempDir) {
        Path dbFile = tempDir.resolve("nested").resolve("medstock-test.json");
        MedStockRepository repo = new MedStockRepository(dbFile);

        Usuario farm = new Usuario("usr-1", "Ana", "farmacia@unifan.edu.br", "123456", PerfilUsuario.ADMIN_FARMACIA, "CRF-1");
        Usuario medUser = new Usuario("usr-2", "Dr. Carlos", "medico@unifan.edu.br", "123456", PerfilUsuario.MEDICO, "CRM-1");
        Usuario pac = new Usuario("usr-3", "Lucas", "paciente@unifan.edu.br", "123456", PerfilUsuario.PACIENTE, "P-1");
        repo.getUsuarios().add(farm);
        repo.getUsuarios().add(medUser);
        repo.getUsuarios().add(pac);

        EstoqueService estoqueService = new EstoqueService(repo);
        ReceitaService receitaService = new ReceitaService(repo, estoqueService);
        AlarmeService alarmeService = new AlarmeService(repo);

        estoqueService.cadastrarMedicamento(new Medicamento(
                "med-1", "7891", "Dipirona", "Dipirona", "Analgésico",
                "500mg", "EMS", "L1", "2028-01-01", 40, 10, "Comprimidos", "P1", false
        ), farm);
        receitaService.emitirReceita("usr-2", "usr-3", "med-1", 10, "1x ao dia", 5);
        alarmeService.criarAlarme("usr-3", "med-1", "09:00", "Após o café");

        assertTrue(Files.exists(dbFile));

        MedStockRepository reloaded = new MedStockRepository(dbFile);
        assertEquals(3, reloaded.getUsuarios().size());
        assertEquals(1, reloaded.getMedicamentos().size());
        assertEquals(1, reloaded.getMovimentacoes().size());
        assertEquals(1, reloaded.getReceitas().size());
        assertEquals(1, reloaded.getAlarmes().size());
        assertTrue(reloaded.findUsuarioById("usr-1").isPresent());
        assertTrue(reloaded.findUsuarioByEmail("MEDICO@UNIFAN.EDU.BR").isPresent());
        assertTrue(reloaded.findMedicamentoById("med-1").isPresent());
    }
}

