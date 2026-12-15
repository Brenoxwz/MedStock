package br.edu.unifan.medstock.service;

import br.edu.unifan.medstock.model.AlarmeDose;
import br.edu.unifan.medstock.model.Medicamento;
import br.edu.unifan.medstock.repository.MedStockRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Serviço de gerenciamento de alarmes e horários de doses de medicamentos.
 */
public class AlarmeService {
    private static final DateTimeFormatter CONFIRM_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final MedStockRepository repository;

    /**
     * Cria o serviço de gestão de alarmes de doses.
     *
     * @param repository repositório central de dados
     */
    public AlarmeService(MedStockRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repositório obrigatório.");
    }

    /**
     * Lista todos os alarmes cadastrados.
     *
     * @return lista de alarmes de doses
     */
    public List<AlarmeDose> listarAlarmes() {
        return repository.getAlarmes();
    }

    /**
     * Cria e persiste um novo alarme de horário de dose para o paciente.
     *
     * @param pacienteId identificador do paciente
     * @param medicamentoId identificador do medicamento
     * @param horario horário programado (ex.: {@code 08:00})
     * @param dosagemInstrucao instrução de uso exibida ao paciente
     * @return alarme criado
     * @throws IllegalArgumentException se o medicamento não existir ou o horário estiver vazio
     */
    public AlarmeDose criarAlarme(String pacienteId, String medicamentoId, String horario, String dosagemInstrucao) {
        if (horario == null || horario.isBlank()) {
            throw new IllegalArgumentException("O horário do alarme é obrigatório.");
        }
        Medicamento med = repository.findMedicamentoById(medicamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Medicamento não encontrado."));

        AlarmeDose alarme = new AlarmeDose();
        alarme.setId("alm-" + UUID.randomUUID().toString().substring(0, 8));
        alarme.setPacienteId(pacienteId);
        alarme.setMedicamentoId(med.getId());
        alarme.setMedicamentoNome(med.getNome());
        alarme.setHorario(horario.trim());
        alarme.setDosagemInstrucao(dosagemInstrucao != null ? dosagemInstrucao : "");
        alarme.setAtivo(true);
        alarme.setTomadoHoje(false);
        alarme.setUltimaConfirmacao("");

        repository.getAlarmes().add(alarme);
        repository.save();
        return alarme;
    }

    /**
     * Alterna o estado de confirmação diária ({@code tomadoHoje}) de um alarme.
     *
     * @param alarmeId identificador do alarme
     * @return alarme atualizado
     * @throws IllegalArgumentException se o alarme não for encontrado
     */
    public AlarmeDose alternarDoseTomada(String alarmeId) {
        AlarmeDose alarme = repository.findAlarmeById(alarmeId)
                .orElseThrow(() -> new IllegalArgumentException("Alarme não encontrado."));
        boolean novoEstado = !alarme.isTomadoHoje();
        alarme.setTomadoHoje(novoEstado);
        alarme.setUltimaConfirmacao(novoEstado ? LocalDateTime.now().format(CONFIRM_FMT) : "");
        repository.save();
        return alarme;
    }

    /**
     * Remove um alarme pelo identificador.
     *
     * @param alarmeId identificador do alarme a excluir
     */
    public void removerAlarme(String alarmeId) {
        repository.getAlarmes().removeIf(a -> Objects.equals(a.getId(), alarmeId));
        repository.save();
    }
}
