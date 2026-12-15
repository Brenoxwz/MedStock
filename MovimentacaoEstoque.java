package br.edu.unifan.medstock.model;

/**
 * Registro imutável de entrada, saída, ajuste ou descarte de estoque para rastreabilidade.
 */
public class MovimentacaoEstoque {
    private String id;
    private String medicamentoId;
    private String medicamentoNome;
    private String usuarioId;
    private String usuarioNome;
    private TipoMovimentacao tipo;
    private int quantidade;
    private int saldoAnterior;
    private int saldoPosterior;
    private String observacao;
    private String dataMovimentacao;

    /**
     * Construtor padrão utilizado na desserialização de dados.
     */
    public MovimentacaoEstoque() {
    }

    /**
     * Cria um registro completo de auditoria de movimentação de estoque.
     *
     * @param id identificador único da movimentação
     * @param medicamentoId identificador do medicamento movimentado
     * @param medicamentoNome nome do medicamento no momento da operação
     * @param usuarioId identificador do usuário operador
     * @param usuarioNome nome do usuário operador
     * @param tipo tipo da movimentação ({@link TipoMovimentacao})
     * @param quantidade quantidade movimentada ou ajustada
     * @param saldoAnterior saldo existente antes da operação
     * @param saldoPosterior saldo resultante após a operação
     * @param observacao justificativa ou referência da operação
     * @param dataMovimentacao timestamp ISO-8601 da operação
     */
    public MovimentacaoEstoque(String id, String medicamentoId, String medicamentoNome,
                               String usuarioId, String usuarioNome, TipoMovimentacao tipo,
                               int quantidade, int saldoAnterior, int saldoPosterior,
                               String observacao, String dataMovimentacao) {
        this.id = id;
        this.medicamentoId = medicamentoId;
        this.medicamentoNome = medicamentoNome;
        this.usuarioId = usuarioId;
        this.usuarioNome = usuarioNome;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.saldoAnterior = saldoAnterior;
        this.saldoPosterior = saldoPosterior;
        this.observacao = observacao;
        this.dataMovimentacao = dataMovimentacao;
    }

    /** @return identificador da movimentação */
    public String getId() { return id; }

    /** @param id identificador da movimentação */
    public void setId(String id) { this.id = id; }

    /** @return identificador do medicamento */
    public String getMedicamentoId() { return medicamentoId; }

    /** @param medicamentoId identificador do medicamento */
    public void setMedicamentoId(String medicamentoId) { this.medicamentoId = medicamentoId; }

    /** @return nome do medicamento */
    public String getMedicamentoNome() { return medicamentoNome; }

    /** @param medicamentoNome nome do medicamento */
    public void setMedicamentoNome(String medicamentoNome) { this.medicamentoNome = medicamentoNome; }

    /** @return identificador do operador */
    public String getUsuarioId() { return usuarioId; }

    /** @param usuarioId identificador do operador */
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    /** @return nome do operador */
    public String getUsuarioNome() { return usuarioNome; }

    /** @param usuarioNome nome do operador */
    public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }

    /** @return tipo da movimentação */
    public TipoMovimentacao getTipo() { return tipo; }

    /** @param tipo tipo da movimentação */
    public void setTipo(TipoMovimentacao tipo) { this.tipo = tipo; }

    /** @return quantidade movimentada */
    public int getQuantidade() { return quantidade; }

    /** @param quantidade quantidade movimentada */
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    /** @return saldo anterior à movimentação */
    public int getSaldoAnterior() { return saldoAnterior; }

    /** @param saldoAnterior saldo anterior à movimentação */
    public void setSaldoAnterior(int saldoAnterior) { this.saldoAnterior = saldoAnterior; }

    /** @return saldo posterior à movimentação */
    public int getSaldoPosterior() { return saldoPosterior; }

    /** @param saldoPosterior saldo posterior à movimentação */
    public void setSaldoPosterior(int saldoPosterior) { this.saldoPosterior = saldoPosterior; }

    /** @return observação registrada na operação */
    public String getObservacao() { return observacao; }

    /** @param observacao observação registrada na operação */
    public void setObservacao(String observacao) { this.observacao = observacao; }

    /** @return data/hora ISO-8601 da movimentação */
    public String getDataMovimentacao() { return dataMovimentacao; }

    /** @param dataMovimentacao data/hora ISO-8601 da movimentação */
    public void setDataMovimentacao(String dataMovimentacao) { this.dataMovimentacao = dataMovimentacao; }
}
