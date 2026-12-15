package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.*;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.service.EstoqueService;
import br.edu.unifan.medstock.service.ReceitaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários das regras de negócio de estoque e dispensação de receitas.
 */
class EstoqueServiceTest {

    private MedStockRepository repository;
    private EstoqueService estoqueService;
    private ReceitaService receitaService;
    private Usuario farmaceutico;
    private Usuario medico;
    private Usuario paciente;

    @BeforeEach
    void setUp() {
        repository = new MedStockRepository(null);
        farmaceutico = new Usuario("u1", "Ana Farmacêutica", "ana@unifan.edu.br", "123", PerfilUsuario.ADMIN_FARMACIA, "CRF-1");
        medico = new Usuario("u2", "Dr. Carlos", "carlos@unifan.edu.br", "123", PerfilUsuario.MEDICO, "CRM-1");
        paciente = new Usuario("u3", "Lucas", "lucas@unifan.edu.br", "123", PerfilUsuario.PACIENTE, "");

        repository.getUsuarios().add(farmaceutico);
        repository.getUsuarios().add(medico);
        repository.getUsuarios().add(paciente);

        estoqueService = new EstoqueService(repository);
        receitaService = new ReceitaService(repository, estoqueService);
    }

    @Test
    void deveCadastrarMedicamentoERegistrarEntradaInicial() {
        Medicamento med = new Medicamento(
                null, "7890001", "Dipirona 500mg", "Dipirona", "Analgésico",
                "500mg", "EMS", "L01", "2028-01-01", 100, 20, "Comprimidos", "P1", false
        );

        Medicamento salvo = estoqueService.cadastrarMedicamento(med, farmaceutico);

        assertNotNull(salvo.getId());
        assertEquals(100, salvo.getQuantidadeAtual());
        assertFalse(salvo.isEstoqueBaixo());
        assertEquals(1, repository.getMovimentacoes().size());
        assertEquals(TipoMovimentacao.ENTRADA, repository.getMovimentacoes().get(0).getTipo());
    }

    @Test
    void deveRejeitarCadastroComNomeVazioOuQuantidadesNegativas() {
        Medicamento semNome = new Medicamento();
        semNome.setNome("   ");
        assertThrows(IllegalArgumentException.class, () -> estoqueService.cadastrarMedicamento(semNome, farmaceutico));

        Medicamento qtdNegativa = new Medicamento();
        qtdNegativa.setNome("Paracetamol");
        qtdNegativa.setQuantidadeAtual(-5);
        assertThrows(IllegalArgumentException.class, () -> estoqueService.cadastrarMedicamento(qtdNegativa, farmaceutico));
    }

    @Test
    void deveBloquearSaidaMaiorQueEstoqueDisponivel() {
        Medicamento med = new Medicamento(
                "m1", "7890002", "Amoxicilina", "Amoxicilina", "Antibiótico",
                "500mg", "Medley", "L02", "2028-01-01", 10, 5, "Cápsulas", "P2", true
        );
        estoqueService.cadastrarMedicamento(med, farmaceutico);

        assertThrows(IllegalStateException.class, () ->
                estoqueService.movimentarEstoque("m1", TipoMovimentacao.SAIDA, 15, "Teste", farmaceutico)
        );
        assertEquals(10, med.getQuantidadeAtual());
    }

    @Test
    void deveProcessarEntradaAjusteEDescarteVencidoComAuditoria() {
        Medicamento med = new Medicamento(
                "m-ops", "7890009", "Insulina", "Insulina", "Endócrino",
                "100UI", "Novo", "L09", LocalDate.now().plusDays(20).toString(),
                20, 10, "Frascos", "G1", false
        );
        estoqueService.cadastrarMedicamento(med, farmaceutico);

        MovimentacaoEstoque entrada = estoqueService.movimentarEstoque("m-ops", TipoMovimentacao.ENTRADA, 10, "Reposição", farmaceutico);
        assertEquals(30, entrada.getSaldoPosterior());

        MovimentacaoEstoque descarte = estoqueService.movimentarEstoque("m-ops", TipoMovimentacao.DESCARTE_VENCIDO, 5, "Lote avariado", farmaceutico);
        assertEquals(25, descarte.getSaldoPosterior());

        MovimentacaoEstoque ajuste = estoqueService.movimentarEstoque("m-ops", TipoMovimentacao.AJUSTE, 40, "Inventário", null);
        assertEquals(40, ajuste.getSaldoPosterior());
        assertEquals("Sistema", ajuste.getUsuarioNome());
    }

    @Test
    void deveValidarParametrosInvalidosNaMovimentacaoERemoverMedicamento() {
        assertThrows(IllegalArgumentException.class, () ->
                estoqueService.movimentarEstoque("m1", null, 5, "Teste", farmaceutico));
        assertThrows(IllegalArgumentException.class, () ->
                estoqueService.movimentarEstoque("m1", TipoMovimentacao.ENTRADA, 0, "Teste", farmaceutico));
        assertThrows(IllegalArgumentException.class, () ->
                estoqueService.movimentarEstoque("inexistente", TipoMovimentacao.ENTRADA, 5, "Teste", farmaceutico));
        assertThrows(IllegalArgumentException.class, () ->
                estoqueService.removerMedicamento("inexistente"));
    }

    @Test
    void deveDetectarAlertaDeEstoqueBaixoAposSaidaEVencimentoProximo() {
        Medicamento med = new Medicamento(
                "m2", "7890003", "Losartana", "Losartana", "Cardio",
                "50mg", "Neo Química", "L03", LocalDate.now().plusDays(15).toString(),
                30, 20, "Comprimidos", "P3", false
        );
        estoqueService.cadastrarMedicamento(med, farmaceutico);

        estoqueService.movimentarEstoque("m2", TipoMovimentacao.SAIDA, 15, "Dispensação", farmaceutico);

        assertEquals(15, med.getQuantidadeAtual());
        assertTrue(med.isEstoqueBaixo());
        assertEquals(1, estoqueService.listarAlertasEstoqueBaixo().size());
        assertEquals(1, estoqueService.listarProximosVencimentos(60).size());

        estoqueService.removerMedicamento("m2");
        assertTrue(estoqueService.listarMedicamentos().isEmpty());
    }

    @Test
    void deveBaixarEstoqueAoDispensarReceitaMedica() {
        Medicamento med = new Medicamento(
                "m3", "7890004", "Omeprazol", "Omeprazol", "Gástrico",
                "20mg", "Eurofarma", "L04", "2028-01-01", 50, 10, "Cápsulas", "P4", false
        );
        estoqueService.cadastrarMedicamento(med, farmaceutico);

        Receita receita = receitaService.emitirReceita("u2", "u3", "m3", 20, "1x ao dia", 10);
        Receita dispensada = receitaService.dispensarReceita(receita.getId(), farmaceutico);

        assertEquals("DISPENSADA", dispensada.getStatus());
        assertEquals(30, med.getQuantidadeAtual());
    }
}
