package br.edu.unifan.medstock.model;

/**
 * Representa uma receita médica vinculada a um médico prescritor,
 * paciente e medicamento.
 */
public class Receita {
    private String id;
    private String codigoReceita;
    private String medicoId;
    private String medicoNome;
    private String pacienteId;
    private String pacienteNome;
    private String medicamentoId;
    private String medicamentoNome;
    private int quantidadePrescrita;
    private String posologia;
    private String dataEmissao;
    private String dataValidade;
    private String status;

    /**
     * Construtor padrão para criação e desserialização de receitas.
     */
    public Receita() {
    }

    /** @return identificador único da receita */
    public String getId() { return id; }

    /** @param id identificador único da receita */
    public void setId(String id) { this.id = id; }

    /** @return código legível da receita (ex.: {@code REC-2026-001}) */
    public String getCodigoReceita() { return codigoReceita; }

    /** @param codigoReceita código legível da receita */
    public void setCodigoReceita(String codigoReceita) { this.codigoReceita = codigoReceita; }

    /** @return identificador do médico prescritor */
    public String getMedicoId() { return medicoId; }

    /** @param medicoId identificador do médico prescritor */
    public void setMedicoId(String medicoId) { this.medicoId = medicoId; }

    /** @return nome do médico prescritor */
    public String getMedicoNome() { return medicoNome; }

    /** @param medicoNome nome do médico prescritor */
    public void setMedicoNome(String medicoNome) { this.medicoNome = medicoNome; }

    /** @return identificador do paciente */
    public String getPacienteId() { return pacienteId; }

    /** @param pacienteId identificador do paciente */
    public void setPacienteId(String pacienteId) { this.pacienteId = pacienteId; }

    /** @return nome do paciente */
    public String getPacienteNome() { return pacienteNome; }

    /** @param pacienteNome nome do paciente */
    public void setPacienteNome(String pacienteNome) { this.pacienteNome = pacienteNome; }

    /** @return identificador do medicamento prescrito */
    public String getMedicamentoId() { return medicamentoId; }

    /** @param medicamentoId identificador do medicamento prescrito */
    public void setMedicamentoId(String medicamentoId) { this.medicamentoId = medicamentoId; }

    /** @return nome do medicamento prescrito */
    public String getMedicamentoNome() { return medicamentoNome; }

    /** @param medicamentoNome nome do medicamento prescrito */
    public void setMedicamentoNome(String medicamentoNome) { this.medicamentoNome = medicamentoNome; }

    /** @return quantidade total prescrita */
    public int getQuantidadePrescrita() { return quantidadePrescrita; }

    /** @param quantidadePrescrita quantidade total prescrita */
    public void setQuantidadePrescrita(int quantidadePrescrita) { this.quantidadePrescrita = quantidadePrescrita; }

    /** @return orientação posológica */
    public String getPosologia() { return posologia; }

    /** @param posologia orientação posológica */
    public void setPosologia(String posologia) { this.posologia = posologia; }

    /** @return data de emissão no formato ISO {@code yyyy-MM-dd} */
    public String getDataEmissao() { return dataEmissao; }

    /** @param dataEmissao data de emissão no formato ISO {@code yyyy-MM-dd} */
    public void setDataEmissao(String dataEmissao) { this.dataEmissao = dataEmissao; }

    /** @return data limite de validade da receita */
    public String getDataValidade() { return dataValidade; }

    /** @param dataValidade data limite de validade da receita */
    public void setDataValidade(String dataValidade) { this.dataValidade = dataValidade; }

    /** @return status atual ({@code PENDENTE}, {@code DISPENSADA} ou {@code CANCELADA}) */
    public String getStatus() { return status; }

    /** @param status status atual da receita */
    public void setStatus(String status) { this.status = status; }
}
