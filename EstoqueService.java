package br.edu.unifan.medstock.service;

import br.edu.unifan.medstock.model.Medicamento;
import br.edu.unifan.medstock.model.MovimentacaoEstoque;
import br.edu.unifan.medstock.model.TipoMovimentacao;
import br.edu.unifan.medstock.model.Usuario;
import br.edu.unifan.medstock.repository.MedStockRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Regras de negócio para cadastro de medicamentos, movimentações de estoque e alertas.
 */
public class EstoqueService {
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private final MedStockRepository repository;

    /**
     * Cria o serviço de gestão de estoque.
     *
     * @param repository repositório central de dados
     */
    public EstoqueService(MedStockRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repositório obrigatório.");
    }

    /**
     * Lista todos os medicamentos cadastrados no catálogo.
     *
     * @return lista de medicamentos
     */
    public List<Medicamento> listarMedicamentos() {
        return repository.getMedicamentos();
    }

    /**
     * Retorna medicamentos cujo saldo atual está igual ou abaixo do estoque mínimo.
     *
     * @return lista de medicamentos em alerta de estoque baixo
     */
    public List<Medicamento> listarAlertasEstoqueBaixo() {
        return repository.getMedicamentos().stream()
                .filter(Medicamento::isEstoqueBaixo)
                .toList();
    }

    /**
     * Retorna medicamentos com validade dentro da janela de dias informada (ou já vencidos).
     *
     * @param dias janela de dias a partir da data corrente
     * @return lista de medicamentos próximos do vencimento
     */
    public List<Medicamento> listarProximosVencimentos(int dias) {
        return repository.getMedicamentos().stream()
                .filter(m -> m.isProximoVencimento(dias))
                .toList();
    }

    /**
     * Cadastra um novo medicamento e registra movimentação inicial de entrada quando houver saldo.
     *
     * @param novo dados do medicamento a cadastrar
     * @param operador usuário responsável pelo cadastro (opcional)
     * @return medicamento persistido com identificador atribuído
     * @throws IllegalArgumentException se o nome estiver vazio ou houver quantidades negativas
     */
    public Medicamento cadastrarMedicamento(Medicamento novo, Usuario operador) {
        if (novo == null || novo.getNome() == null || novo.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do medicamento é obrigatório.");
        }
        if (novo.getQuantidadeAtual() < 0 || novo.getEstoqueMinimo() < 0) {
            throw new IllegalArgumentException("Quantidades de estoque não podem ser negativas.");
        }
        if (novo.getId() == null || novo.getId().isBlank()) {
            novo.setId("med-" + UUID.randomUUID().toString().substring(0, 8));
        }
        repository.getMedicamentos().add(novo);

        if (novo.getQuantidadeAtual() > 0 && operador != null) {
            registrarMovimento(novo, operador, TipoMovimentacao.ENTRADA,
                    novo.getQuantidadeAtual(), 0, novo.getQuantidadeAtual(),
                    "Saldo inicial no cadastro do medicamento");
        }
        repository.save();
        return novo;
    }

    /**
     * Executa uma movimentação auditável de estoque e persiste o novo saldo.
     *
     * @param medicamentoId identificador do medicamento
     * @param tipo tipo da movimentação ({@code ENTRADA}, {@code SAIDA}, {@code AJUSTE}, {@code DESCARTE_VENCIDO})
     * @param quantidade quantidade positiva da operação
     * @param observacao justificativa ou referência
     * @param operador usuário responsável pela operação
     * @return registro imutável da movimentação gerada
     * @throws IllegalArgumentException se a quantidade for inválida ou o medicamento não existir
     * @throws IllegalStateException se uma saída ou descarte exceder o saldo disponível
     */
    public MovimentacaoEstoque movimentarEstoque(String medicamentoId, TipoMovimentacao tipo,
                                                   int quantidade, String observacao, Usuario operador) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de movimentação inválido.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade movimentada deve ser maior que zero.");
        }
        Medicamento med = repository.findMedicamentoById(medicamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Medicamento não encontrado: " + medicamentoId));

        int saldoAnterior = med.getQuantidadeAtual();
        int saldoPosterior = calcularNovoSaldo(med, tipo, quantidade, saldoAnterior);

        med.setQuantidadeAtual(saldoPosterior);
        MovimentacaoEstoque mov = registrarMovimento(
                med, operador, tipo, quantidade, saldoAnterior, saldoPosterior, observacao
        );
        repository.save();
        return mov;
    }

    /**
     * Remove um medicamento do catálogo pelo identificador.
     *
     * @param medicamentoId identificador do medicamento
     * @throws IllegalArgumentException se o identificador não existir
     */
    public void removerMedicamento(String medicamentoId) {
        boolean removed = repository.getMedicamentos().removeIf(m -> Objects.equals(m.getId(), medicamentoId));
        if (!removed) {
            throw new IllegalArgumentException("Medicamento não encontrado para exclusão.");
        }
        repository.save();
    }

    private int calcularNovoSaldo(Medicamento med, TipoMovimentacao tipo, int quantidade, int saldoAnterior) {
        return switch (tipo) {
            case ENTRADA -> saldoAnterior + quantidade;
            case SAIDA, DESCARTE_VENCIDO -> {
                if (saldoAnterior < quantidade) {
                    throw new IllegalStateException(
                            "Estoque insuficiente para " + med.getNome() +
                                    ". Disponível: " + saldoAnterior + ", solicitado: " + quantidade);
                }
                yield saldoAnterior - quantidade;
            }
            case AJUSTE -> quantidade;
        };
    }

    private MovimentacaoEstoque registrarMovimento(Medicamento med, Usuario operador, TipoMovimentacao tipo,
                                                   int quantidade, int saldoAnterior, int saldoPosterior,
                                                   String observacao) {
        MovimentacaoEstoque mov = new MovimentacaoEstoque(
                "mov-" + UUID.randomUUID().toString().substring(0, 8),
                med.getId(),
                med.getNome(),
                operador != null ? operador.getId() : "sistema",
                operador != null ? operador.getNome() : "Sistema",
                tipo,
                quantidade,
                saldoAnterior,
                saldoPosterior,
                observacao != null ? observacao : "",
                LocalDateTime.now().format(ISO_FORMAT)
        );
        repository.getMovimentacoes().add(0, mov);
        return mov;
    }
}
