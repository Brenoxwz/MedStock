package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.Medicamento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para regras de domínio de {@link Medicamento}.
 */
class MedicamentoTest {

    @Test
    void deveDetectarEstoqueBaixoQuandoSaldoIgualOuMenorAoMinimo() {
        Medicamento noLimite = new Medicamento(
                "m1", "7891", "Losartana", "Losartana", "Cardio",
                "50mg", "Neo Química", "L1", "2028-01-01", 20, 20, "Comprimidos", "P1", false
        );
        Medicamento acima = new Medicamento(
                "m2", "7892", "Dipirona", "Dipirona", "Analgésico",
                "500mg", "EMS", "L2", "2028-01-01", 25, 20, "Comprimidos", "P2", false
        );

        assertTrue(noLimite.isEstoqueBaixo());
        assertFalse(acima.isEstoqueBaixo());
    }

    @Test
    void deveDetectarProximoVencimentoEVencidoCorretamente() {
        String em15Dias = LocalDate.now().plusDays(15).toString();
        String em120Dias = LocalDate.now().plusDays(120).toString();
        String ontem = LocalDate.now().minusDays(1).toString();

        Medicamento proximo = new Medicamento();
        proximo.setDataValidade(em15Dias);

        Medicamento distante = new Medicamento();
        distante.setDataValidade(em120Dias);

        Medicamento vencido = new Medicamento();
        vencido.setDataValidade(ontem);

        assertTrue(proximo.isProximoVencimento(60));
        assertFalse(proximo.isVencido());

        assertFalse(distante.isProximoVencimento(60));
        assertFalse(distante.isVencido());

        assertTrue(vencido.isProximoVencimento(60));
        assertTrue(vencido.isVencido());
    }

    @Test
    void deveTratarDatasNulasOuInvalidasSemLancarExcecao() {
        Medicamento semData = new Medicamento();
        Medicamento dataInvalida = new Medicamento();
        dataInvalida.setDataValidade("data-invalida");

        assertFalse(semData.isProximoVencimento(60));
        assertFalse(semData.isVencido());
        assertFalse(dataInvalida.isProximoVencimento(60));
        assertFalse(dataInvalida.isVencido());
    }

    @Test
    void devePermitirAtualizarTodosOsCamposViaSetters() {
        Medicamento med = new Medicamento();
        med.setId("med-99");
        med.setCodigoBarras("789999");
        med.setNome("Clonazepam");
        med.setPrincipioAtivo("Clonazepam");
        med.setCategoria("Psicotrópico");
        med.setDosagem("2 mg");
        med.setFabricante("Roche");
        med.setLote("LOT-99");
        med.setDataValidade("2028-10-10");
        med.setQuantidadeAtual(30);
        med.setEstoqueMinimo(10);
        med.setUnidadeMedida("Comprimidos");
        med.setLocalizacao("Cofre");
        med.setControlado(true);

        assertEquals("med-99", med.getId());
        assertEquals("789999", med.getCodigoBarras());
        assertEquals("Clonazepam", med.getNome());
        assertEquals("Clonazepam", med.getPrincipioAtivo());
        assertEquals("Psicotrópico", med.getCategoria());
        assertEquals("2 mg", med.getDosagem());
        assertEquals("Roche", med.getFabricante());
        assertEquals("LOT-99", med.getLote());
        assertEquals("2028-10-10", med.getDataValidade());
        assertEquals(30, med.getQuantidadeAtual());
        assertEquals(10, med.getEstoqueMinimo());
        assertEquals("Comprimidos", med.getUnidadeMedida());
        assertEquals("Cofre", med.getLocalizacao());
        assertTrue(med.isControlado());
    }
}

