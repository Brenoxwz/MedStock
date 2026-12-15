package br.edu.unifan.medstock.model;

/**
 * Representa um alarme de horário de dose configurado para um paciente.
 */
public class AlarmeDose {
    private String id;
    private String pacienteId;
    private String medicamentoId;
    private String medicamentoNome;
    private String horario;
    private String dosagemInstrucao;
    private boolean ativo;
    private boolean tomadoHoje;
    private String ultimaConfirmacao;

    /**
     * Construtor padrão para criação e desserialização de alarmes.
     */
    public AlarmeDose() {
    }

    /** @return identificador único do alarme */
    public String getId() { return id; }

    /** @param id identificador único do alarme */
    public void setId(String id) { this.id = id; }

    /** @return identificador do paciente */
    public String getPacienteId() { return pacienteId; }

    /** @param pacienteId identificador do paciente */
    public void setPacienteId(String pacienteId) { this.pacienteId = pacienteId; }

    /** @return identificador do medicamento associado */
    public String getMedicamentoId() { return medicamentoId; }

    /** @param medicamentoId identificador do medicamento associado */
    public void setMedicamentoId(String medicamentoId) { this.medicamentoId = medicamentoId; }

    /** @return nome do medicamento associado */
    public String getMedicamentoNome() { return medicamentoNome; }

    /** @param medicamentoNome nome do medicamento associado */
    public void setMedicamentoNome(String medicamentoNome) { this.medicamentoNome = medicamentoNome; }

    /** @return horário programado no formato {@code HH:mm} */
    public String getHorario() { return horario; }

    /** @param horario horário programado no formato {@code HH:mm} */
    public void setHorario(String horario) { this.horario = horario; }

    /** @return instrução de posologia exibida ao paciente */
    public String getDosagemInstrucao() { return dosagemInstrucao; }

    /** @param dosagemInstrucao instrução de posologia exibida ao paciente */
    public void setDosagemInstrucao(String dosagemInstrucao) { this.dosagemInstrucao = dosagemInstrucao; }

    /** @return {@code true} se o alarme estiver ativo */
    public boolean isAtivo() { return ativo; }

    /** @param ativo {@code true} se o alarme estiver ativo */
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    /** @return {@code true} se a dose do dia já tiver sido confirmada */
    public boolean isTomadoHoje() { return tomadoHoje; }

    /** @param tomadoHoje {@code true} se a dose do dia já tiver sido confirmada */
    public void setTomadoHoje(boolean tomadoHoje) { this.tomadoHoje = tomadoHoje; }

    /** @return data/hora da última confirmação ou string vazia */
    public String getUltimaConfirmacao() { return ultimaConfirmacao; }

    /** @param ultimaConfirmacao data/hora da última confirmação */
    public void setUltimaConfirmacao(String ultimaConfirmacao) { this.ultimaConfirmacao = ultimaConfirmacao; }
}
