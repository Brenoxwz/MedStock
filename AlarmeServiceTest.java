package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.AlarmeDose;
import br.edu.unifan.medstock.model.Medicamento;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.service.AlarmeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para gerenciamento de alarmes e confirmação diária de doses em {@link AlarmeService}.
 */
class AlarmeServiceTest {

    private AlarmeService alarmeService;

    @BeforeEach
    void setUp() {
        MedStockRepository repository = new MedStockRepository(null);
        repository.getMedicamentos().add(new Medicamento(
                "med-1", "7891", "Omeprazol 20mg", "Omeprazol", "Gástrico",
                "20mg", "Eurofarma", "L1", "2028-01-01", 50, 10, "Cápsulas", "P1", false
        ));
        alarmeService = new AlarmeService(repository);
    }

    @Test
    void deveCriarAlternarDoseTomadaERemoverAlarme() {
        AlarmeDose alarme = alarmeService.criarAlarme("usr-3", "med-1", "08:00", "1 cápsula em jejum");

        assertNotNull(alarme.getId());
        assertTrue(alarme.isAtivo());
        assertFalse(alarme.isTomadoHoje());
        assertEquals(1, alarmeService.listarAlarmes().size());

        AlarmeDose confirmado = alarmeService.alternarDoseTomada(alarme.getId());
        assertTrue(confirmado.isTomadoHoje());
        assertFalse(confirmado.getUltimaConfirmacao().isBlank());

        AlarmeDose desmarcado = alarmeService.alternarDoseTomada(alarme.getId());
        assertFalse(desmarcado.isTomadoHoje());
        assertEquals("", desmarcado.getUltimaConfirmacao());

        alarmeService.removerAlarme(alarme.getId());
        assertTrue(alarmeService.listarAlarmes().isEmpty());
    }

    @Test
    void deveRejeitarAlarmeComHorarioVazioOuMedicamentoInexistente() {
        assertThrows(IllegalArgumentException.class, () ->
                alarmeService.criarAlarme("usr-3", "med-1", "  ", "instrucao"));
        assertThrows(IllegalArgumentException.class, () ->
                alarmeService.criarAlarme("usr-3", "nao-existe", "09:00", "instrucao"));
        assertThrows(IllegalArgumentException.class, () ->
                alarmeService.alternarDoseTomada("alm-inexistente"));
    }
}

