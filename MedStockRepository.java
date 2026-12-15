package br.edu.unifan.medstock.repository;

import br.edu.unifan.medstock.model.*;
import br.edu.unifan.medstock.server.JsonUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Repositório responsável por carregar e persistir os dados do sistema em arquivo JSON.
 *
 * <p>Pode operar tanto em memória (passando {@code storagePath = null} para testes unitários)
 * quanto persistindo de forma sincronizada em disco.</p>
 */
public class MedStockRepository {
    private final Path storagePath;
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Medicamento> medicamentos = new ArrayList<>();
    private final List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();
    private final List<Receita> receitas = new ArrayList<>();
    private final List<AlarmeDose> alarmes = new ArrayList<>();

    /**
     * Inicializa o repositório e carrega registros existentes caso o arquivo em disco exista.
     *
     * @param storagePath caminho do arquivo JSON de persistência, ou {@code null} para modo em memória
     */
    public MedStockRepository(Path storagePath) {
        this.storagePath = storagePath;
        if (storagePath != null && Files.exists(storagePath)) {
            loadFromDisk();
        }
    }

    /** @return lista sincronizada de usuários cadastrados */
    public synchronized List<Usuario> getUsuarios() {
        return usuarios;
    }

    /** @return lista sincronizada de medicamentos cadastrados */
    public synchronized List<Medicamento> getMedicamentos() {
        return medicamentos;
    }

    /** @return lista sincronizada de movimentações de estoque */
    public synchronized List<MovimentacaoEstoque> getMovimentacoes() {
        return movimentacoes;
    }

    /** @return lista sincronizada de receitas médicas */
    public synchronized List<Receita> getReceitas() {
        return receitas;
    }

    /** @return lista sincronizada de alarmes de doses */
    public synchronized List<AlarmeDose> getAlarmes() {
        return alarmes;
    }

    /**
     * Busca um usuário pelo identificador único.
     *
     * @param id identificador do usuário
     * @return {@link Optional} contendo o usuário encontrado, se existir
     */
    public synchronized Optional<Usuario> findUsuarioById(String id) {
        return usuarios.stream().filter(u -> Objects.equals(u.getId(), id)).findFirst();
    }

    /**
     * Busca um usuário pelo e-mail institucional ignorando maiúsculas/minúsculas.
     *
     * @param email e-mail do usuário
     * @return {@link Optional} contendo o usuário encontrado, se existir
     */
    public synchronized Optional<Usuario> findUsuarioByEmail(String email) {
        return usuarios.stream().filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    /**
     * Busca um medicamento pelo identificador único.
     *
     * @param id identificador do medicamento
     * @return {@link Optional} contendo o medicamento encontrado, se existir
     */
    public synchronized Optional<Medicamento> findMedicamentoById(String id) {
        return medicamentos.stream().filter(m -> Objects.equals(m.getId(), id)).findFirst();
    }

    /**
     * Busca uma receita pelo identificador único.
     *
     * @param id identificador da receita
     * @return {@link Optional} contendo a receita encontrada, se existir
     */
    public synchronized Optional<Receita> findReceitaById(String id) {
        return receitas.stream().filter(r -> Objects.equals(r.getId(), id)).findFirst();
    }

    /**
     * Busca um alarme de dose pelo identificador único.
     *
     * @param id identificador do alarme
     * @return {@link Optional} contendo o alarme encontrado, se existir
     */
    public synchronized Optional<AlarmeDose> findAlarmeById(String id) {
        return alarmes.stream().filter(a -> Objects.equals(a.getId(), id)).findFirst();
    }

    /**
     * Persiste todas as coleções no arquivo JSON configurado, se houver caminho em disco.
     *
     * @throws IllegalStateException caso ocorra falha de escrita em disco
     */
    public synchronized void save() {
        if (storagePath == null) {
            return;
        }
        try {
            if (storagePath.getParent() != null) {
                Files.createDirectories(storagePath.getParent());
            }
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("usuarios", usuarios.stream().map(MedStockRepository::toMap).toList());
            root.put("medicamentos", medicamentos.stream().map(MedStockRepository::toMap).toList());
            root.put("movimentacoes", movimentacoes.stream().map(MedStockRepository::toMap).toList());
            root.put("receitas", receitas.stream().map(MedStockRepository::toMap).toList());
            root.put("alarmes", alarmes.stream().map(MedStockRepository::toMap).toList());
            Files.writeString(storagePath, JsonUtil.stringify(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao salvar banco de dados em " + storagePath, e);
        }
    }

    private synchronized void loadFromDisk() {
        try {
            String raw = Files.readString(storagePath, StandardCharsets.UTF_8);
            Map<String, Object> root = JsonUtil.parseObject(raw);

            usuarios.clear();
            for (Map<String, Object> m : getMapList(root, "usuarios")) {
                usuarios.add(mapToUsuario(m));
            }
            medicamentos.clear();
            for (Map<String, Object> m : getMapList(root, "medicamentos")) {
                medicamentos.add(mapToMedicamento(m));
            }
            movimentacoes.clear();
            for (Map<String, Object> m : getMapList(root, "movimentacoes")) {
                movimentacoes.add(mapToMovimentacao(m));
            }
            receitas.clear();
            for (Map<String, Object> m : getMapList(root, "receitas")) {
                receitas.add(mapToReceita(m));
            }
            alarmes.clear();
            for (Map<String, Object> m : getMapList(root, "alarmes")) {
                alarmes.add(mapToAlarme(m));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao carregar banco de dados em " + storagePath, e);
        }
    }

    private static Usuario mapToUsuario(Map<String, Object> m) {
        return new Usuario(
                str(m, "id"), str(m, "nome"), str(m, "email"), str(m, "senha"),
                PerfilUsuario.valueOf(str(m, "perfil")), str(m, "registro")
        );
    }

    private static Medicamento mapToMedicamento(Map<String, Object> m) {
        return new Medicamento(
                str(m, "id"), str(m, "codigoBarras"), str(m, "nome"), str(m, "principioAtivo"),
                str(m, "categoria"), str(m, "dosagem"), str(m, "fabricante"), str(m, "lote"),
                str(m, "dataValidade"), num(m, "quantidadeAtual"), num(m, "estoqueMinimo"),
                str(m, "unidadeMedida"), str(m, "localizacao"), bool(m, "controlado")
        );
    }

    private static MovimentacaoEstoque mapToMovimentacao(Map<String, Object> m) {
        return new MovimentacaoEstoque(
                str(m, "id"), str(m, "medicamentoId"), str(m, "medicamentoNome"),
                str(m, "usuarioId"), str(m, "usuarioNome"),
                TipoMovimentacao.valueOf(str(m, "tipo")),
                num(m, "quantidade"), num(m, "saldoAnterior"), num(m, "saldoPosterior"),
                str(m, "observacao"), str(m, "dataMovimentacao")
        );
    }

    private static Receita mapToReceita(Map<String, Object> m) {
        Receita r = new Receita();
        r.setId(str(m, "id"));
        r.setCodigoReceita(str(m, "codigoReceita"));
        r.setMedicoId(str(m, "medicoId"));
        r.setMedicoNome(str(m, "medicoNome"));
        r.setPacienteId(str(m, "pacienteId"));
        r.setPacienteNome(str(m, "pacienteNome"));
        r.setMedicamentoId(str(m, "medicamentoId"));
        r.setMedicamentoNome(str(m, "medicamentoNome"));
        r.setQuantidadePrescrita(num(m, "quantidadePrescrita"));
        r.setPosologia(str(m, "posologia"));
        r.setDataEmissao(str(m, "dataEmissao"));
        r.setDataValidade(str(m, "dataValidade"));
        r.setStatus(str(m, "status"));
        return r;
    }

    private static AlarmeDose mapToAlarme(Map<String, Object> m) {
        AlarmeDose a = new AlarmeDose();
        a.setId(str(m, "id"));
        a.setPacienteId(str(m, "pacienteId"));
        a.setMedicamentoId(str(m, "medicamentoId"));
        a.setMedicamentoNome(str(m, "medicamentoNome"));
        a.setHorario(str(m, "horario"));
        a.setDosagemInstrucao(str(m, "dosagemInstrucao"));
        a.setAtivo(bool(m, "ativo"));
        a.setTomadoHoje(bool(m, "tomadoHoje"));
        a.setUltimaConfirmacao(str(m, "ultimaConfirmacao"));
        return a;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> getMapList(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (!(val instanceof List<?> rawList)) {
            return List.of();
        }
        List<Map<String, Object>> result = new ArrayList<>(rawList.size());
        for (Object item : rawList) {
            if (item instanceof Map<?, ?> itemMap) {
                result.add((Map<String, Object>) itemMap);
            }
        }
        return result;
    }

    private static String str(Map<String, Object> m, String key) {
        Object val = m.get(key);
        return val == null ? "" : String.valueOf(val);
    }

    private static int num(Map<String, Object> m, String key) {
        Object val = m.get(key);
        return val instanceof Number n ? n.intValue() : 0;
    }

    private static boolean bool(Map<String, Object> m, String key) {
        Object val = m.get(key);
        return val instanceof Boolean b && b;
    }

    /**
     * Converte um {@link Usuario} em mapa completo para persistência em disco.
     *
     * @param u usuário de domínio
     * @return mapa chave-valor para serialização JSON
     */
    public static Map<String, Object> toMap(Usuario u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("nome", u.getNome());
        m.put("email", u.getEmail());
        m.put("senha", u.getSenha());
        m.put("perfil", u.getPerfil().name());
        m.put("registro", u.getRegistro());
        return m;
    }

    /**
     * Converte um {@link Usuario} em mapa público sem expor a senha.
     *
     * @param u usuário de domínio
     * @return mapa público para respostas da API REST
     */
    public static Map<String, Object> toPublicUserMap(Usuario u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("nome", u.getNome());
        m.put("email", u.getEmail());
        m.put("perfil", u.getPerfil().name());
        m.put("perfilDescricao", u.getPerfil().getDescricao());
        m.put("registro", u.getRegistro());
        return m;
    }

    /**
     * Converte um {@link Medicamento} em mapa incluindo os indicadores calculados de alerta.
     *
     * @param med medicamento de domínio
     * @return mapa serializável para JSON
     */
    public static Map<String, Object> toMap(Medicamento med) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", med.getId());
        m.put("codigoBarras", med.getCodigoBarras());
        m.put("nome", med.getNome());
        m.put("principioAtivo", med.getPrincipioAtivo());
        m.put("categoria", med.getCategoria());
        m.put("dosagem", med.getDosagem());
        m.put("fabricante", med.getFabricante());
        m.put("lote", med.getLote());
        m.put("dataValidade", med.getDataValidade());
        m.put("quantidadeAtual", med.getQuantidadeAtual());
        m.put("estoqueMinimo", med.getEstoqueMinimo());
        m.put("unidadeMedida", med.getUnidadeMedida());
        m.put("localizacao", med.getLocalizacao());
        m.put("controlado", med.isControlado());
        m.put("estoqueBaixo", med.isEstoqueBaixo());
        m.put("proximoVencimento", med.isProximoVencimento(60));
        m.put("vencido", med.isVencido());
        return m;
    }

    /**
     * Converte uma {@link MovimentacaoEstoque} em mapa serializável.
     *
     * @param mov movimentação auditável
     * @return mapa serializável para JSON
     */
    public static Map<String, Object> toMap(MovimentacaoEstoque mov) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", mov.getId());
        m.put("medicamentoId", mov.getMedicamentoId());
        m.put("medicamentoNome", mov.getMedicamentoNome());
        m.put("usuarioId", mov.getUsuarioId());
        m.put("usuarioNome", mov.getUsuarioNome());
        m.put("tipo", mov.getTipo().name());
        m.put("quantidade", mov.getQuantidade());
        m.put("saldoAnterior", mov.getSaldoAnterior());
        m.put("saldoPosterior", mov.getSaldoPosterior());
        m.put("observacao", mov.getObservacao());
        m.put("dataMovimentacao", mov.getDataMovimentacao());
        return m;
    }

    /**
     * Converte uma {@link Receita} em mapa serializável.
     *
     * @param r receita médica
     * @return mapa serializável para JSON
     */
    public static Map<String, Object> toMap(Receita r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("codigoReceita", r.getCodigoReceita());
        m.put("medicoId", r.getMedicoId());
        m.put("medicoNome", r.getMedicoNome());
        m.put("pacienteId", r.getPacienteId());
        m.put("pacienteNome", r.getPacienteNome());
        m.put("medicamentoId", r.getMedicamentoId());
        m.put("medicamentoNome", r.getMedicamentoNome());
        m.put("quantidadePrescrita", r.getQuantidadePrescrita());
        m.put("posologia", r.getPosologia());
        m.put("dataEmissao", r.getDataEmissao());
        m.put("dataValidade", r.getDataValidade());
        m.put("status", r.getStatus());
        return m;
    }

    /**
     * Converte um {@link AlarmeDose} em mapa serializável.
     *
     * @param a alarme de dose
     * @return mapa serializável para JSON
     */
    public static Map<String, Object> toMap(AlarmeDose a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("pacienteId", a.getPacienteId());
        m.put("medicamentoId", a.getMedicamentoId());
        m.put("medicamentoNome", a.getMedicamentoNome());
        m.put("horario", a.getHorario());
        m.put("dosagemInstrucao", a.getDosagemInstrucao());
        m.put("ativo", a.isAtivo());
        m.put("tomadoHoje", a.isTomadoHoje());
        m.put("ultimaConfirmacao", a.getUltimaConfirmacao());
        return m;
    }
}
