package br.edu.unifan.medstock.service;

import br.edu.unifan.medstock.model.Medicamento;
import br.edu.unifan.medstock.model.Receita;
import br.edu.unifan.medstock.model.TipoMovimentacao;
import br.edu.unifan.medstock.model.Usuario;
import br.edu.unifan.medstock.repository.MedStockRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Serviço para emissão médica e dispensação farmacêutica de receitas com baixa automática no estoque.
 */
public class ReceitaService {
    private final MedStockRepository repository;
    private final EstoqueService estoqueService;

    /**
     * Cria o serviço de gestão de receitas médicas.
     *
     * @param repository repositório central de dados
     * @param estoqueService serviço de estoque utilizado na baixa automática
     */
    public ReceitaService(MedStockRepository repository, EstoqueService estoqueService) {
        this.repository = Objects.requireNonNull(repository, "Repositório obrigatório.");
        this.estoqueService = Objects.requireNonNull(estoqueService, "EstoqueService obrigatório.");
    }

    /**
     * Lista todas as receitas médicas registradas.
     *
     * @return lista de receitas
     */
    public List<Receita> listarReceitas() {
        return repository.getReceitas();
    }

    /**
     * Emite uma nova receita médica com status inicial {@code PENDENTE}.
     *
     * @param medicoId identificador do médico prescritor
     * @param pacienteId identificador do paciente
     * @param medicamentoId identificador do medicamento prescrito
     * @param quantidadePrescrita quantidade total prescrita (maior que zero)
     * @param posologia instruções posológicas
     * @param diasValidade prazo de validade da receita em dias (mínimo 1)
     * @return receita criada e persistida
     * @throws IllegalArgumentException se algum vínculo não existir ou a quantidade for inválida
     */
    public Receita emitirReceita(String medicoId, String pacienteId, String medicamentoId,
                                 int quantidadePrescrita, String posologia, int diasValidade) {
        if (quantidadePrescrita <= 0) {
            throw new IllegalArgumentException("A quantidade prescrita deve ser positiva.");
        }
        Usuario medico = repository.findUsuarioById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico não encontrado."));
        Usuario paciente = repository.findUsuarioById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado."));
        Medicamento med = repository.findMedicamentoById(medicamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Medicamento não encontrado."));

        Receita r = new Receita();
        r.setId("rec-" + UUID.randomUUID().toString().substring(0, 8));
        r.setCodigoReceita("REC-2026-" + String.format("%03d", repository.getReceitas().size() + 1));
        r.setMedicoId(medico.getId());
        r.setMedicoNome(medico.getNome());
        r.setPacienteId(paciente.getId());
        r.setPacienteNome(paciente.getNome());
        r.setMedicamentoId(med.getId());
        r.setMedicamentoNome(med.getNome());
        r.setQuantidadePrescrita(quantidadePrescrita);
        r.setPosologia(posologia);
        r.setDataEmissao(LocalDate.now().toString());
        r.setDataValidade(LocalDate.now().plusDays(Math.max(diasValidade, 1)).toString());
        r.setStatus("PENDENTE");

        repository.getReceitas().add(0, r);
        repository.save();
        return r;
    }

    /**
     * Dispensa uma receita pendente realizando a baixa automática no estoque.
     *
     * @param receitaId identificador da receita a dispensar
     * @param farmaceutico usuário responsável pela dispensação
     * @return receita atualizada com status {@code DISPENSADA}
     * @throws IllegalArgumentException se a receita não for encontrada
     * @throws IllegalStateException se a receita já estiver processada ou houver saldo insuficiente
     */
    public Receita dispensarReceita(String receitaId, Usuario farmaceutico) {
        Receita receita = repository.findReceitaById(receitaId)
                .orElseThrow(() -> new IllegalArgumentException("Receita não encontrada."));
        if (!"PENDENTE".equals(receita.getStatus())) {
            throw new IllegalStateException("A receita já foi processada com status: " + receita.getStatus());
        }

        estoqueService.movimentarEstoque(
                receita.getMedicamentoId(),
                TipoMovimentacao.SAIDA,
                receita.getQuantidadePrescrita(),
                "Dispensação da receita " + receita.getCodigoReceita() + " (" + receita.getPacienteNome() + ")",
                farmaceutico
        );

        receita.setStatus("DISPENSADA");
        repository.save();
        return receita;
    }
}
